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

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.client.RestTestClient;

import xyz.opcal.cloud.commons.web.WebConstants;

@ActiveProfiles("requestId")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
class LogRequestIdTests {

	public static final String GET_USER_API = "/user/{id}";
	private @Autowired RestTestClient restTestClient;

	@Test
	void getUser() {
		Map<String, Object> urlVariables = new HashMap<>();
		urlVariables.put("id", 100);
		restTestClient.get().uri(GET_USER_API, urlVariables).exchange().expectStatus().isOk();

		restTestClient.get().uri(GET_USER_API, urlVariables).headers(headers -> {
			headers.set(WebConstants.HEADER_X_REQUEST_ID, String.valueOf(System.currentTimeMillis()));
		}).exchange().expectStatus().isOk();
	}

}
