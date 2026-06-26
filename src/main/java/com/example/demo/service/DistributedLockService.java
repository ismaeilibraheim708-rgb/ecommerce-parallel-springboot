
package com.example.demo.service;
import org.springframework.stereotype.Service;
import java.util.concurrent.ConcurrentHashMap;
@Service
public class DistributedLockService {
private final ConcurrentHashMap<String,Boolean> map=new ConcurrentHashMap<>();
public boolean lock(String k){return map.putIfAbsent(k,true)==null;}
public void unlock(String k){map.remove(k);} }
