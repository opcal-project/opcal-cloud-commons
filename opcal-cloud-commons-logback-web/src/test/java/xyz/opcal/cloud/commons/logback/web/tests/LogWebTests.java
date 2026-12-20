/*
 * Copyright 2020-2026 Opcal.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package xyz.opcal.cloud.commons.logback.web.tests;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient;

import xyz.opcal.cloud.commons.logback.web.LogWebApplication;
import xyz.opcal.cloud.commons.web.WebConstants;

@AutoConfigureRestTestClient
@SpringBootTest(classes = LogWebApplication.class, webEnvironment = WebEnvironment.RANDOM_PORT)
@TestMethodOrder(OrderAnnotation.class)
class LogWebTests {

	public static final String GET_API = "/get";
	public static final String POST_API = "/post";
	public static final String DELETE_API = "/delete?name={name}&id={id}";

	private @Autowired RestTestClient restTestClient;

	@Test
	@Order(0)
	void testGet() {
		restTestClient.get().uri(GET_API).exchange().expectStatus().isOk();

		restTestClient.get().uri(GET_API).headers(headers -> {
			headers.set(WebConstants.HEADER_X_REQUEST_ID, String.valueOf(System.currentTimeMillis()));
		}).exchange().expectStatus().isOk();

		restTestClient.get().uri(GET_API).headers(headers -> {
			headers.set(WebConstants.HEADER_X_REQUEST_ID, UUID.randomUUID().toString());
			headers.setContentType(MediaType.IMAGE_GIF);
		}).exchange().expectStatus().isOk();

		restTestClient.get().uri("/skip/get").headers(headers -> {
			headers.set(WebConstants.HEADER_X_REQUEST_ID, UUID.randomUUID().toString());
		}).exchange().expectStatus().isOk();
	}

	@Test
	@Order(1)
	void testPost() {

		restTestClient.post().uri(POST_API).body(UUID.randomUUID()).exchange().expectStatus().isOk();

		restTestClient.post().uri(POST_API).body(UUID.randomUUID()).headers(headers -> {
			headers.set(WebConstants.HEADER_X_REQUEST_ID, String.valueOf(System.currentTimeMillis()));
			headers.set(WebConstants.HEADER_W_CONNECTING_IP, "10.0.0.1");
		}).exchange().expectStatus().isOk();

		restTestClient.post().uri(POST_API).body(UUID.randomUUID()).headers(headers -> {
			headers.set(WebConstants.HEADER_X_REQUEST_ID, UUID.randomUUID().toString());
			headers.set(WebConstants.HEADER_CF_CONNECTING_IP, "10.0.0.2");
		}).exchange().expectStatus().isOk();

		restTestClient.post().uri(POST_API).body(UUID.randomUUID()).headers(headers -> {
			headers.set(WebConstants.HEADER_X_REQUEST_ID, String.valueOf(System.currentTimeMillis()));
			headers.set(WebConstants.HEADER_X_REAL_IP, "10.0.0.3");
		}).exchange().expectStatus().isOk();

		restTestClient.post().uri(POST_API).body(UUID.randomUUID()).headers(headers -> {
			headers.set(WebConstants.HEADER_X_REQUEST_ID, UUID.randomUUID().toString());
			headers.set(WebConstants.HEADER_X_REAL_IP, WebConstants.LOCALHOST_IP);
		}).exchange().expectStatus().isOk();
	}

	@Test
	@Order(2)
	void testDelete() {

		Map<String, Object> urlVariables = new HashMap<>();
		urlVariables.put("id", System.currentTimeMillis());
		urlVariables.put("name", UUID.randomUUID());

		restTestClient.delete().uri(DELETE_API, urlVariables).headers(headers -> {
			headers.set(WebConstants.HEADER_X_REQUEST_ID, String.valueOf(System.currentTimeMillis()));
			headers.set(WebConstants.HEADER_X_REAL_IP, "10.0.0.4");
		}).exchange().expectStatus().isOk();

	}

}
