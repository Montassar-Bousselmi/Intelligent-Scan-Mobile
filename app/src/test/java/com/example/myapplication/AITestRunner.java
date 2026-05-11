package com.example.myapplication;

import com.example.myapplication.network.GroqClient;

import java.util.concurrent.CountDownLatch;

public class AITestRunner {

    public static void main(String[] args) {
        System.out.println("Starting AI Test with Groq...");

        String testInput = "Artificial intelligence (AI) is intelligence demonstrated by machines, " +
                "as opposed to the natural intelligence displayed by animals including humans. " +
                "AI research has been defined as the field of study of intelligent agents, " +
                "which refers to any system that perceives its environment and takes actions " +
                "that maximize its chance of achieving its goals.";

        String prompt = "Summarize the following text. Fix errors and format it nicely. " +
                "Return ONLY the processed note content with a Title, Summary, and Key Points.\n" +
                "Text to process:\n" + testInput;

        CountDownLatch latch = new CountDownLatch(1);

        System.out.println("Sending request to Groq...");

        GroqClient.generate(prompt, new GroqClient.GroqCallback() {
            @Override
            public void onSuccess(String result) {
                System.out.println("\n========================================");
                System.out.println("            AI TEST SUCCESSFUL          ");
                System.out.println("========================================\n");
                System.out.println(result);
                System.out.println("\n========================================");
                latch.countDown();
            }

            @Override
            public void onError(Throwable throwable) {
                System.out.println("\n========================================");
                System.out.println("             AI TEST FAILED             ");
                System.out.println("========================================");
                System.out.println("Error: " + throwable.getMessage());
                throwable.printStackTrace();
                System.out.println("========================================");
                latch.countDown();
            }
        });

        try {
            latch.await();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        
        System.exit(0);
    }
}
