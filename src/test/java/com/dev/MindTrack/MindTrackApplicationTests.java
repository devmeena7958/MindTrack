//package com.dev.MindTrack;
//
//import org.junit.jupiter.api.Test;
//import org.springframework.ai.embedding.EmbeddingModel;
//import org.springframework.boot.CommandLineRunner;
//import org.springframework.boot.test.context.SpringBootTest;
//import org.springframework.stereotype.Component;
//
//@SpringBootTest
//class MindTrackApplicationTests {
//
//	@Test
//	void contextLoads() {
//
//		@Component
//        class EmbeddingTest implements CommandLineRunner {
//
//			private final EmbeddingModel embeddingModel;
//
//			public EmbeddingTest(EmbeddingModel embeddingModel) {
//				this.embeddingModel = embeddingModel;
//			}
//
//			@Override
//			public void run(String... args) {
//
//				String text = "I want to become a backend developer";
//
//				float[] embedding = embeddingModel.embed(text);
//
//				System.out.println("Embedding generated!");
//				System.out.println("Dimensions: " + embedding.length);
//				System.out.println("First value: " + embedding[0]);
//			}
//		}
//	}
//}
