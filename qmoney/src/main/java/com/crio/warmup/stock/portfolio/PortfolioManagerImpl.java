
package com.crio.warmup.stock.portfolio;

import static java.time.temporal.ChronoUnit.DAYS;
import static java.time.temporal.ChronoUnit.SECONDS;
import com.crio.warmup.stock.PortfolioManagerApplication;
import java.util.concurrent.*;
import com.crio.warmup.stock.dto.AnnualizedReturn;
import com.crio.warmup.stock.dto.Candle;
import com.crio.warmup.stock.dto.PortfolioTrade;
import com.crio.warmup.stock.dto.TiingoCandle;
import com.crio.warmup.stock.exception.StockQuoteServiceException;
import com.crio.warmup.stock.quotes.StockQuotesService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import org.springframework.web.client.RestTemplate;

public class PortfolioManagerImpl implements PortfolioManager {



  private static String token="2a9a0fe652cb1603e4fcf993a6a36954ac2b0b7e";
  
  private RestTemplate restTemplate;
 private StockQuotesService stockQuotesService;
  // Caution: Do not delete or modify the constructor, or else your build will break!
  // This is absolutely necessary for backward compatibility
  protected PortfolioManagerImpl(RestTemplate restTemplate) {
    this.restTemplate = restTemplate;
  }


  //TODO: CRIO_TASK_MODULE_REFACTOR
  // 1. Now we want to convert our code into a module, so we will not call it from main anymore.
  //    Copy your code from Module#3 PortfolioManagerApplication#calculateAnnualizedReturn
  //    into #calculateAnnualizedReturn function here and ensure it follows the method signature.
  // 2. Logic to read Json file and convert them into Objects will not be required further as our
  //    clients will take care of it, going forward.

  // Note:
  // Make sure to exercise the tests inside PortfolioManagerTest using command below:
  // ./gradlew test --tests PortfolioManagerTest

  //CHECKSTYLE:OFF




  protected PortfolioManagerImpl(StockQuotesService stockQuotesService) {
   this.stockQuotesService=stockQuotesService;

  }


private Comparator<AnnualizedReturn> getComparator() {
    return Comparator.comparing(AnnualizedReturn::getAnnualizedReturn).reversed();
  }

  //CHECKSTYLE:OFF

  // TODO: CRIO_TASK_MODULE_REFACTOR
  //  Extract the logic to call Tiingo third-party APIs to a separate function.
  //  Remember to fill out the buildUri function and use that.


  public List<Candle> getStockQuote(String symbol, LocalDate from, LocalDate to)
      throws JsonProcessingException , StockQuoteServiceException ,Exception{
      //Candle []candles=restTemplate.getForObject(buildUri(symbol, from, to),TiingoCandle[].class);
     //return List.of(candles);
     return stockQuotesService.getStockQuote(symbol, from, to);
  }
  

  
 


  protected String buildUri(String symbol, LocalDate startDate, LocalDate endDate) {
      //  String uriTemplate = "https:api.tiingo.com/tiingo/daily/$SYMBOL/prices?"
      //       + "startDate=$STARTDATE&endDate=$ENDDATE&token=$APIKEY";
      //       return uriTemplate;
      String uri = "https://api.tiingo.com/tiingo/daily/" + symbol + "/prices?startDate="
        + startDate.toString() + "&endDate=" + endDate.toString() + "&token=" + token;

    return uri;

  }


  @Override
  public List<AnnualizedReturn> calculateAnnualizedReturn(List<PortfolioTrade> portfolioTrades,
      LocalDate endDate) {
  
    List<AnnualizedReturn>f=new ArrayList<>();
    for(PortfolioTrade trade:portfolioTrades)
    {
      long daysBetween = ChronoUnit.DAYS.between(trade.getPurchaseDate(), endDate);
      double yearsBetween = (double)daysBetween/365.24;
      List<Candle> candles=new ArrayList<>();
      try {
         candles=getStockQuote(trade.getSymbol(), trade.getPurchaseDate(), endDate);
      } catch (JsonProcessingException e) {
        // TODO Auto-generated catch block
        e.printStackTrace();
      }
      catch(StockQuoteServiceException e)
      {
        e.getMessage();
      }
      catch(Exception e)
      {
        e.getMessage();
      }
      Double buying_price=PortfolioManagerApplication.getOpeningPriceOnStartDate(candles);
      Double selling_price=PortfolioManagerApplication.getClosingPriceOnEndDate(candles);
      //double total_returns = ((PortfolioManagerApplication.getClosingPriceOnEndDate(PortfolioManagerApplication.fetchCandles(trade, endDate, token))*trade.getQuantity()) - (PortfolioManagerApplication.getOpeningPriceOnStartDate(PortfolioManagerApplication.fetchCandles(trade, endDate, token)))*trade.getQuantity()) / (PortfolioManagerApplication.getOpeningPriceOnStartDate(PortfolioManagerApplication.fetchCandles(trade, endDate, token))*trade.getQuantity());
      //double annualized_returns = Math.pow(1+total_returns, 1/yearsBetween) - 1;
      double total_returns = ((selling_price) - (buying_price)) / (buying_price);
      double annualized_returns = Math.pow(1+total_returns, 1.0/yearsBetween) - 1;
      f.add(new AnnualizedReturn(trade.getSymbol(), annualized_returns, total_returns));
    }
    f.sort(getComparator());
    /*Collections.sort(f,new Comparator<AnnualizedReturn>() {

      @Override
      public int compare(AnnualizedReturn arg0, AnnualizedReturn arg1) {
        // TODO Auto-generated method stub

        return Double.compare(arg1.getAnnualizedReturn(),arg0.getAnnualizedReturn());
      }
      
    });*/
    
    return f;
  }


  @Override
public List<AnnualizedReturn> calculateAnnualizedReturnParallel(
         List<PortfolioTrade> portfolioTrades, LocalDate endDate, int numThreads)
         throws InterruptedException, StockQuoteServiceException {

     ExecutorService executor = Executors.newFixedThreadPool(numThreads);
     List<Future<AnnualizedReturn>> futures = new ArrayList<>();

     try {
        for (PortfolioTrade trade : portfolioTrades) {
             Callable<AnnualizedReturn> task = () -> {
                 long daysBetween = ChronoUnit.DAYS.between(trade.getPurchaseDate(), endDate);
                double yearsBetween = (double) daysBetween / 365.24;
                 List<Candle> candles=new ArrayList<>();

                 try {
                     candles = getStockQuote(trade.getSymbol(), trade.getPurchaseDate(), endDate);
                } catch (JsonProcessingException e) {
                     e.printStackTrace();
    
                }

                 if (candles == null || candles.isEmpty()) {
                     throw new StockQuoteServiceException("No stock data available for " + trade.getSymbol());
                }

                 Double buyingPrice = PortfolioManagerApplication.getOpeningPriceOnStartDate(candles);
                 Double sellingPrice = PortfolioManagerApplication.getClosingPriceOnEndDate(candles);
                
                double totalReturns = (sellingPrice - buyingPrice) / buyingPrice;
                double annualizedReturns = Math.pow(1 + totalReturns, 1.0 / yearsBetween) - 1;

                 return new AnnualizedReturn(trade.getSymbol(), annualizedReturns, totalReturns);
            };

             futures.add(executor.submit(task));
         }

        List<AnnualizedReturn> results = new ArrayList<>();
        for (Future<AnnualizedReturn> future : futures) {
            try {
                results.add(future.get());
             } catch (ExecutionException e) {
                 
             throw new StockQuoteServiceException("Rate limit exceeded");
                
           }}
              

        results.sort(Comparator.comparingDouble(AnnualizedReturn::getAnnualizedReturn).reversed());
        return results;
     } finally {
        executor.shutdown();
    }

   // List<PortfolioTrade> portfolioTrades, LocalDate endDate, int numThreads)
   /* throws InterruptedException, StockQuoteServiceException {
  
      ExecutorService executor = Executors.newFixedThreadPool(numThreads);

        List<Future<AnnualizedReturn>> futures = new ArrayList<>();

        
        for (int i = 0; i < numThreads && i< portfolioTrades.size(); i++) {
            Callable<AnnualizedReturn> task = new TaskCallable(endDate,portfolioTrades.get(i));
            Future<AnnualizedReturn> future = executor.submit(task);
            futures.add(future);
        }

        // Collect the results from the futures
        List<AnnualizedReturn> results = new ArrayList<>();
        for (Future<AnnualizedReturn> future : futures) {
            try {
                AnnualizedReturn annualizedReturn = future.get();
                results.add(annualizedReturn);
            } catch (InterruptedException | ExecutionException e) {
                throw new StockQuoteServiceException("Rate limit excided");
            }
        }
        executor.shutdown();
        Collections.sort(results,getComparator());
        return results;
}

class TaskCallable implements Callable<AnnualizedReturn> {
  PortfolioTrade trades;
  LocalDate endDate;


  public TaskCallable(LocalDate endDate, PortfolioTrade trades) {
      this.endDate = endDate;
      this.trades = trades;
  }

  @Override
  public AnnualizedReturn call() throws Exception {
    List<Candle> candles = stockQuotesService.getStockQuote(trades.getSymbol(), trades.getPurchaseDate(), endDate);
    // if(candles != null){
      Candle tiingoCandle = candles.get(0);
      Candle tiingoCandlelast = candles.get(candles.size()-1);
      AnnualizedReturn annualizedReturn = calculateAnnualizedReturns(tiingoCandlelast.getDate(), trades, tiingoCandle.getOpen(), tiingoCandlelast.getClose());
      return annualizedReturn;
  }
}
public static AnnualizedReturn calculateAnnualizedReturns(LocalDate endDate,
      PortfolioTrade trade, Double buyPrice, Double sellPrice) {
        double totalReturn  = (double)(sellPrice - buyPrice) / buyPrice;
        double year=(double)ChronoUnit.DAYS.between(trade.getPurchaseDate(), endDate)/365;
        double annualizedReturn = Math.pow(++totalReturn,1/year)-1;

      return new AnnualizedReturn(trade.getSymbol(), annualizedReturn, totalReturn);
  }*/

}}
