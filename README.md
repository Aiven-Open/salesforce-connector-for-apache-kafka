<!--
    Copyright 2026 Aiven Oy and project contributors

    Licensed under the Apache License, Version 2.0 (the "License");
    you may not use this file except in compliance with the License.
    You may obtain a copy of the License at

    https://www.apache.org/licenses/LICENSE-2.0

    Unless required by applicable law or agreed to in writing,
    software distributed under the License is distributed on an
    "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
    KIND, either express or implied.  See the License for the
    specific language governing permissions and limitations
    under the License.

    SPDX-License-Identifier: Apache-2
-->
Aiven connectors for Salesforce on Apache Kafka
======================

[![Main checks](https://github.com/Aiven-Open/salesforce-connector-for-apache-kafka/actions/workflows/Merge_check.yml/badge.svg)](https://github.com/Aiven-Open/salesforce-connector-for-apache-kafka/actions/workflows/Merge_check.yml)

This is an open source connector developed by Aiven for the community that integrates with Apache Kafka and Salesforce providing both Sink and Source Connectors.

Overview
========

## Features
 
 - A utility library to connect to and provide convenience methods for Salesforce interactions. 
 - An Apache Kafka source connector for Salesforce.

## Prerequisites

* Java 17
* Maven

## Authentication

The connectors authenticate with Salesforce using the OAuth 2.0 **client credentials flow**. This is the only supported OAuth flow. See the Salesforce documentation for [all available OAuth authorization flows](https://help.salesforce.com/s/articleView?id=xcloud.remoteaccess_oauth_flows_ca.htm&language=en_US) and the [client credentials flow](https://help.salesforce.com/s/articleView?language=en_US&id=sf.remoteaccess_oauth_client_credentials_flow.htm) in particular.

| Configuration key | Description |
|---|---|
| `salesforce.client.id` | The Consumer Key of the Salesforce Connected App or External Client App. |
| `salesforce.client.secret` | The Consumer Secret of the Salesforce Connected App or External Client App. |
| `salesforce.oauth.uri` | The OAuth token endpoint for your organization, for example `https://<MyDomain>.my.salesforce.com/services/oauth2/token`. Must use `https://`. |
| `salesforce.uri` | The Salesforce domain URI used for Bulk API requests. |

Salesforce setup requirements:

 - The app must have the client credentials flow enabled. New integrations should use an External Client App, because creation of new Connected Apps is disabled by default since Salesforce Spring '26. Existing Connected Apps continue to work.
 - An execution ("Run As") user must be assigned to the app. For an External Client App, enable the flow and select the user in the app's Policies settings. The user must have the API Only User permission. All API calls are made with this user's permissions, so use a dedicated integration user with a scoped permission set.
 - The token endpoint must be your organization's My Domain URL. `login.salesforce.com` and `test.salesforce.com` are not supported for this flow.

Internally, the connector requests an access token with the client id and secret and sends it as a Bearer token on all API requests.

## Documentation

Documentation for this project can be found at https://aiven-open.github.io/salesforce-connector-for-apache-kafka.  Documentation can be generated from source by executing: `mvn site site:stage`.  The documentation will then be found in `/target/staging`.

This project is built upon [Aiven framework for connectors on Apache Kafka](https://github.com/Aiven-Open/aiven-kafka-connector-framework) and familuraity with the [framework documentation](httpd://aiven-open.github.io/aiven-kafka-connector-framework) is recommended.

License
============
Salesforce Connector for Apache Kafka is licensed under the Apache License, version 2.0. Full license text is available in the [LICENSE](LICENSE) file.

Please note that the project explicitly does not require a CLA (Contributor License Agreement) from its contributors.

Contact
============
Bug reports and patches are very welcome, please post them as GitHub issues and pull requests at https://github.com/aiven/salesforce-connector-for-apache-kafka . 
To report any possible vulnerabilities or other serious issues please see our [security](SECURITY.md) policy.
