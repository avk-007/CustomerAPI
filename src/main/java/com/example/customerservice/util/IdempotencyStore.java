package com.example.customerservice.util;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class IdempotencyStore {
    private final Map<String, ResponseEntity<?>> store = new ConcurrentHashMap<>();

    public boolean hasKey(String key) { return store.containsKey(key); }
    public ResponseEntity<?> getResponse(String key) { return store.get(key); }
    public void save(String key, ResponseEntity<?> response) { store.put(key, response); }
}


/*
@Component	Marks class for Spring bean creation
private final Map ...	Declares thread-safe storage
hasKey(String key)	Checks if store contains key
getResponse(String key)	Retrieves response for key
save(String key, ResponseEntity<?>)	Stores response for key

Every line in this class supports a simple storage mechanism
for HTTP responses keyed by a string, making repeated requests with the same key idempotent
*/
