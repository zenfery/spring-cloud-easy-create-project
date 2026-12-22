package cc.zenfery.easycreateproject.example.boot4x.controller;

import java.util.HashMap;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import cc.zenfery.easycreateproject.response.ResponseException;

@RestController
public class ResponseExampleController {

  /**
   * hello response
   * @return
   */
  @GetMapping(value = "/hello")
  public Map<String, Object> helloResponse(){
    Map<String, Object> result = new HashMap<>();
    result.put("hello", "hello world");
    return result;
  }

  @GetMapping(value = "/hello-string")
  public String helloStringResponse(){
    return "hello string";
  }

  @GetMapping(value = "/hello-exception")
  public String helloException(){
    throw new ResponseException("HelloError", "Sorry, Hello Exception happen!!!");
  }
}
