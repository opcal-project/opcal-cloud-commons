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

package xyz.opcal.cloud.commons.integration;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.client.RestTestClient;

import xyz.opcal.cloud.commons.integration.entity.User;
import xyz.opcal.cloud.commons.web.WebConstants;

@ActiveProfiles("request")
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@TestMethodOrder(OrderAnnotation.class)
@AutoConfigureRestTestClient
class LogRequestTests {

	public static final String ADD_USER_API = "/user/add";
	public static final String UPDATE_USER_API = "/user/{id}?name={name}&age={age}";

	@Autowired
	RestTestClient restTestClient;

	@Test
	@Order(0)
	void addUser() {
		User user = new User();
		user.setId(1000);
		user.setName("Tom");
		user.setAge(15);

		restTestClient.post().uri(ADD_USER_API).body(user).exchange().expectStatus().isOk();

		restTestClient.post().uri(ADD_USER_API).body(user).headers(headers -> {
			headers.set(WebConstants.HEADER_X_REQUEST_ID, String.valueOf(System.currentTimeMillis()));
			headers.set(WebConstants.HEADER_W_CONNECTING_IP, "10.0.0.1");
		}).exchange().expectStatus().isOk();

		restTestClient.post().uri(ADD_USER_API).body(user).headers(headers -> {
			headers.set(WebConstants.HEADER_X_REQUEST_ID, String.valueOf(System.currentTimeMillis()));
			headers.set(WebConstants.HEADER_W_CONNECTING_IP, "10.0.0.2");
		}).exchange().expectStatus().isOk();

		restTestClient.post().uri(ADD_USER_API).body(user).headers(headers -> {
			headers.set(WebConstants.HEADER_X_REQUEST_ID, String.valueOf(System.currentTimeMillis()));
			headers.set(WebConstants.HEADER_W_CONNECTING_IP, "10.0.0.3");
		}).exchange().expectStatus().isOk();

		restTestClient.post().uri(ADD_USER_API).body(user).headers(headers -> {
			headers.set(WebConstants.HEADER_X_REQUEST_ID, String.valueOf(System.currentTimeMillis()));
			headers.set(WebConstants.HEADER_W_CONNECTING_IP, WebConstants.LOCALHOST_IP);
		}).exchange().expectStatus().isOk();

	}

	@Test
	@Order(1)
	void updateUser() {

		Map<String, Object> urlVariables = new HashMap<>();
		urlVariables.put("id", 999);
		urlVariables.put("name", "Marry");
		urlVariables.put("age", 20);

		restTestClient.post().uri(UPDATE_USER_API, urlVariables).headers(headers -> {
			headers.set(WebConstants.HEADER_X_REQUEST_ID, String.valueOf(System.currentTimeMillis()));
			headers.set(WebConstants.HEADER_W_CONNECTING_IP, "10.0.0.4");
		}).exchange().expectStatus().isOk();

	}

}
