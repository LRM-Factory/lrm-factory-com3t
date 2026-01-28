package com.senolys.com3t.configuration;

import org.apache.http.conn.ssl.NoopHostnameVerifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.elasticsearch.client.ClientConfiguration;
import org.springframework.data.elasticsearch.client.elc.ElasticsearchClients;
import org.springframework.data.elasticsearch.client.elc.ElasticsearchConfiguration;
import org.springframework.data.elasticsearch.repository.config.EnableElasticsearchRepositories;

import javax.net.ssl.HostnameVerifier;
import java.time.Duration;
import java.time.temporal.ChronoUnit;

@Configuration
@EnableElasticsearchRepositories
public class ElasticClientConfig extends ElasticsearchConfiguration {
	
	@Value("${com3t.elastic.url}")
	private String url;

	@Value("${com3t.elastic.socket.timeout}")
	private Integer soTimeout;

	@Value("${com3t.elastic.connect.timeout}")
	private Integer coTimeout;

	/**
	 * To connect with elasticsearch server / container
	 */
    @Override
    public ClientConfiguration clientConfiguration() {
		return ClientConfiguration.builder()
				.connectedTo(url)
				.withConnectTimeout(coTimeout)
				.withSocketTimeout(Duration.ofSeconds(soTimeout))
				.build();
	}
}