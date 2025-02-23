
package com.crio.warmup.stock.quotes;

import static java.time.temporal.ChronoUnit.DAYS;
import static java.time.temporal.ChronoUnit.SECONDS;
import com.crio.warmup.stock.dto.AlphavantageCandle;
import com.crio.warmup.stock.dto.AlphavantageDailyResponse;
import com.crio.warmup.stock.dto.Candle;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.crio.warmup.stock.exception.*;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.web.client.RestTemplate;
import java.util.ArrayList;
public class AlphavantageService implements StockQuotesService {
  
  private static String token="T8QCL4NGY5U68LSG"; 
  public static String getToken() {
    return token;
  }

  private RestTemplate restTemplate;
  AlphavantageService(RestTemplate restTemplate)
  {
    this.restTemplate=restTemplate;
  }

  @Override
  public List<Candle> getStockQuote(String symbol, LocalDate from, LocalDate to)
      throws JsonProcessingException {
    // TODO Auto-generated method stub
    AlphavantageDailyResponse response=new AlphavantageDailyResponse();
    //String string = restTemplate.getForObject("https:www.alphavantage.co/query?function=TIME_SERIES_DAILY_ADJUSTED&symbol="+symbol+"&apikey="+getToken(), String.class);
  //System.out.println(string +"taha...");
  try
  {
   // String string = restTemplate.getForObject("https:www.alphavantage.co/query?function=TIME_SERIES_DAILY_ADJUSTED&symbol="+symbol+"&apikey="+getToken(), String.class);
  //System.out.println(string +"taha...");
    response=restTemplate.getForObject("https:www.alphavantage.co/query?function=TIME_SERIES_DAILY_ADJUSTED&symbol="+symbol+"&apikey="+getToken(),AlphavantageDailyResponse.class);
    if(response==null)
      throw new StockQuoteServiceException("Reponse is null");
     if(!(response instanceof AlphavantageDailyResponse))
    {
      throw new StockQuoteServiceException("Reponse is not instance of Alphavanatage");
    }
    
      List<Candle>result=new ArrayList<>();
      for(LocalDate date:response.getCandles().keySet())
      {
        if(date.isAfter(from) && date.isBefore(to)|| date.isEqual(from)|| date.isEqual(to))
        {
            AlphavantageCandle acandle=response.getCandles().get(date);
            acandle.setDate(date);
            result.add(acandle);
      }}
      result.sort(Comparator.comparing(Candle::getDate));
    return result;
    }catch(StockQuoteServiceException s)
    {
     System.out.println(s.getMessage());
    }
    catch(RuntimeException e)
    {
     System.out.println(e.getMessage());
    }
    return null;
  }
  private  ObjectMapper getObjectMapper() {
    ObjectMapper objectMapper = new ObjectMapper();
    objectMapper.registerModule(new JavaTimeModule());
    return objectMapper;
  }
  // TODO: CRIO_TASK_MODULE_ADDITIONAL_REFACTOR
  //  Implement the StockQuoteService interface as per the contracts. Call Alphavantage service
  //  to fetch daily adjusted data for last 20 years.
  //  Refer to documentation here: https://www.alphavantage.co/documentation/
  //  --
  //  The implementation of this functions will be doing following tasks:
  //    1. Build the appropriate url to communicate with third-party.
  //       The url should consider startDate and endDate if it is supported by the provider.
  //    2. Perform third-party communication with the url prepared in step#1
  //    3. Map the response and convert the same to List<Candle>
  //    4. If the provider does not support startDate and endDate, then the implementation
  //       should also filter the dates based on startDate and endDate. Make sure that
  //       result contains the records for for startDate and endDate after filtering.
  //    5. Return a sorted List<Candle> sorted ascending based on Candle#getDate
  //  IMP: Do remember to write readable and maintainable code, There will be few functions like
  //    Checking if given date falls within provided date range, etc.
  //    Make sure that you write Unit tests for all such functions.
  //  Note:
  //  1. Make sure you use {RestTemplate#getForObject(URI, String)} else the test will fail.
  //  2. Run the tests using command below and make sure it passes:
  //    ./gradlew test --tests AlphavantageServiceTest
  //CHECKSTYLE:OFF
    //CHECKSTYLE:ON
  // TODO: CRIO_TASK_MODULE_ADDITIONAL_REFACTOR
  //  1. Write a method to create appropriate url to call Alphavantage service. The method should
  //     be using configurations provided in the {@link @application.properties}.
  //  2. Use this method in #getStockQuote.

}

