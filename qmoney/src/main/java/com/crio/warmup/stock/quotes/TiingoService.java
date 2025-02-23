
package com.crio.warmup.stock.quotes;

import com.crio.warmup.stock.dto.Candle;
import com.crio.warmup.stock.dto.TiingoCandle;
import com.crio.warmup.stock.exception.StockQuoteServiceException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import org.springframework.web.client.RestTemplate;

public class TiingoService implements StockQuotesService {


  private RestTemplate restTemplate=new RestTemplate();
  private static String token="2a9a0fe652cb1603e4fcf993a6a36954ac2b0b7e";
  public TiingoService(RestTemplate restTemplate) {
    this.restTemplate = restTemplate;
  }

  @Override
  public List<Candle> getStockQuote(String symbol, LocalDate from, LocalDate to)
      throws JsonProcessingException {
    // TODO Auto-generated method stub
    Candle []candles=null;
    try
    {
    String candleString=restTemplate.getForObject("https://api.tiingo.com/tiingo/daily/"+symbol+"/prices?startDate="+from+"&endDate="+to+"&token="+token,String.class);
    if(candleString==null)
    {
      throw new StockQuoteServiceException("Response is null");
    }
    candles=getObjectMapper().readValue(candleString, TiingoCandle[].class);
    if(!(candles instanceof TiingoCandle[]))
    throw new StockQuoteServiceException("Response is not instanceof TiingoCandle[]");
    }catch(StockQuoteServiceException s)
    {
      System.out.println(s.getMessage());
    }
    catch(RuntimeException e)
    {
    System.out.println(e.getMessage());
    }
     return List.of(candles);
  }
  private  ObjectMapper getObjectMapper() {
    ObjectMapper objectMapper = new ObjectMapper();
    objectMapper.registerModule(new JavaTimeModule());
    return objectMapper;
  }
  // TODO: CRIO_TASK_MODULE_ADDITIONAL_REFACTOR
  //  Implement getStockQuote method below that was also declared in the interface.

  // Note:
  // 1. You can move the code from PortfolioManagerImpl#getStockQuote inside newly created method.
  // 2. Run the tests using command below and make sure it passes.
  //    ./gradlew test --tests TiingoServiceTest


  //CHECKSTYLE:OFF

  // TODO: CRIO_TASK_MODULE_ADDITIONAL_REFACTOR
  //  Write a method to create appropriate url to call the Tiingo API.


}
