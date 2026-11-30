/*
 * Copyright 2026 Aiven Oy
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package io.aiven.kafka.connect.salesforce.common.auth.credentials;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * This class allows a client id and client secret to login to salesforce using the OAuth2 client
 * credentials flow and retrieve an access token for authentication.
 */
public class Oauth2Login {
  private static final Logger LOGGER = LoggerFactory.getLogger(Oauth2Login.class);
  private final String URI;
  private final HttpClient client;
  ObjectMapper mapper = new ObjectMapper();

  /**
   * Constructor for Oauth2Login
   *
   * @param uri The Uri to authenticate against
   * @param client The Http Client to use for authentication
   * @throws IllegalArgumentException If the uri is not valid the constructor will throw an
   *     IllegalArgumentException
   */
  public Oauth2Login(String uri, HttpClient client) throws IllegalArgumentException {
    this.URI = uri;
    validateUri(URI);
    this.client = client;
  }

  /**
   * Validate the supplied URI to make sure it is using the proper scheme
   *
   * @param uri the uri in string form that is to be validated
   */
  private void validateUri(String uri) {
    if (!uri.startsWith("https://")) {
      throw new IllegalArgumentException(
          "Provided URI for Salesforce authentication schema must be secure https://");
    }
  }

  /**
   * Gets an access token from salesforce for authentication using the client credentials OAuth2
   * flow
   *
   * @param clientId Specifies the clientId that is configured in Salesforce for OAuth2
   *     authentication
   * @param clientSecret Specifies the client Secret that is configured in Salesforce for OAuth2
   *     authentication
   * @return Access Token for the Salesforce organization
   */
  public String getAccessToken(String clientId, String clientSecret) {

    // For this flow, requests to https://login.salesforce.com and
    // https://test.salesforce.com aren't supported. Use your My Domain URL instead.
    SalesforceClientCredentials creds = new SalesforceClientCredentials(clientId, clientSecret);
    try {
      URI uri = new URI(URI);
      HttpRequest request =
          HttpRequest.newBuilder(uri)
              .header("Content-Type", "application/x-www-form-urlencoded")
              .POST(HttpRequest.BodyPublishers.ofString(creds.toFormUrlEncodedFormat()))
              .build();
      CompletableFuture<HttpResponse<String>> future =
          client.sendAsync(request, HttpResponse.BodyHandlers.ofString());
      HttpResponse<String> response = future.get();
      if (response.statusCode() == 200) {
        Oauth2Credentials credentials = mapper.readValue(response.body(), Oauth2Credentials.class);
        return credentials.getAccess_token();
      } else {
        // TODO improve exception information
        throw new RuntimeException(
            String.format(
                "Invalid response code received from Salesforce oauth flow %s",
                response.statusCode()));
      }

    } catch (URISyntaxException
        | ExecutionException
        | InterruptedException
        | JsonProcessingException e) {
      LOGGER.error("Exception thrown authenticating with oauth", e);
      throw new RuntimeException(e);
    }
  }
}
