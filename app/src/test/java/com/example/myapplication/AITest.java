package com.example.myapplication;

import com.example.myapplication.network.GroqClient;

import org.junit.Test;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.fail;

public class AITest {

    @Test
    public void testGroq() throws InterruptedException {
        String testInput = "The quick brown fox jumps over the lazy dog. This is a test of the Groq AI capabilities.";
        
        String prompt = "Summarize the following text. Fix errors and format it nicely. " +
                "Return ONLY the processed note content with a Title, Summary, and Key Points.\n" +
                "Text to process:\n" + testInput;

        System.out.println("Sending request to Groq...");

        CountDownLatch latch = new CountDownLatch(1);

        GroqClient.generate(prompt, new GroqClient.GroqCallback() {
            @Override
            public void onSuccess(String result) {
                System.out.println("--- GROQ RESPONSE ---");
                System.out.println(result);
                System.out.println("-----------------------");
                assertNotNull(result);
                latch.countDown();
            }

            @Override
            public void onError(Throwable throwable) {
                System.err.println("Error: " + throwable.getMessage());
                fail(throwable.getMessage());
                latch.countDown();
            }
        });

        if (!latch.await(30, TimeUnit.SECONDS)) {
            fail("Test timed out");
        }
    }
}
