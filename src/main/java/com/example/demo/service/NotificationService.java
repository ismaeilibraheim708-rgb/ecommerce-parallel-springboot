
package com.example.demo.service;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
@Service
public class NotificationService {
@Async
public void send(Long id){
try{
System.out.println("Thread="+Thread.currentThread().getName());
Thread.sleep(2000);
System.out.println("Notification done for "+id);
}catch(Exception e){}}}
