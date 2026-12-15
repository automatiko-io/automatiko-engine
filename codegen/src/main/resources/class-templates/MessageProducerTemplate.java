package com.myspace.demo;


import java.util.Optional;
import java.util.TimeZone;

import io.automatiko.engine.api.runtime.process.NodeInstance;
import io.automatiko.engine.api.runtime.process.ProcessInstance;
import io.automatiko.engine.api.event.DataEvent;

import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.util.StdDateFormat;

import org.eclipse.microprofile.reactive.messaging.Message;

@SuppressWarnings({ "rawtypes", "unchecked" })
public class MessageProducer {
    
    Object emitter;
    
    Optional<Boolean> useCloudEvents = Optional.of(true);
    private ObjectMapper json = JsonMapper.builder()
            .defaultDateFormat(new StdDateFormat().withColonInTimeZone(true).withTimeZone(TimeZone.getDefault()))
            .build();

    public void configure() {
		
    }
    
	public void produce(ProcessInstance pi, NodeInstance nodeInstance, $Type$ eventData) {
               
    }
	    
	private Message<?> marshall(ProcessInstance pi, $Type$ eventData) {
	    try {
	        
	        if (useCloudEvents.orElse(true)) {
        	    $DataEventType$ event = new $DataEventType$("", "", eventData);
        	    return Message.of(json.writeValueAsBytes(event));
	        } else {
	            return Message.of(json.writeValueAsBytes(eventData));
	        }
	    } catch (Exception e) {
	        throw new RuntimeException(e);
	    }
	}
}