
package com.example.demo.controller;
import com.example.demo.service.ProductService;
import org.springframework.web.bind.annotation.*;
import java.util.concurrent.*;
@RestController
@RequestMapping("/api/test")
public class LoadTestController {
private final ProductService service;
public LoadTestController(ProductService service){this.service=service;}
@PostMapping("/100")
public String test(@RequestParam Long id) throws Exception{
ExecutorService ex=Executors.newFixedThreadPool(100);
CountDownLatch l=new CountDownLatch(100);
for(int i=0;i<100;i++){
ex.submit(()->{try{service.buy(id);System.out.println("OK");}catch(Exception e){System.out.println("FAIL");}finally{l.countDown();}});
}
l.await(); return "DONE"; }
}
