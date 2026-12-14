package com.app.demo.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.session.DefaultSessionService;
import org.springframework.ai.session.InMemorySessionRepository;
import org.springframework.ai.session.SessionRepository;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.ai.session.compaction.TurnCountTrigger;
import org.springframework.ai.session.compaction.WindowCompactionStrategy;
import org.springframework.ai.session.jdbc.JdbcSessionRepository;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;

import javax.sql.DataSource;
import java.util.List;

@Configuration
public class ProjectConfig {

    @Value("classpath:/promptTemplates/SystemPromptTemplate.st")
    Resource systemPromptTemplate;

    @Bean
    public ChatClient chatClient(ChatClient.Builder clientBuilder, DataSource dataSource){
        return clientBuilder
                .defaultAdvisors(SessionAdvisors.builder(sessionService(sessionRepository(dataSource)))
                        .compaction(new TurnCountTrigger(5),
                                WindowCompactionStrategy.builder().lastTurns(5).build())
                        .build())
//                .defaultSystem(systemPromptTemplate)
                .build();
    }

    @Bean
    public SessionRepository sessionRepository(DataSource dataSource){
        return JdbcSessionRepository.builder()
                .dataSource(dataSource)
                .build();
    }

    @Bean
    public SessionService sessionService(SessionRepository sessionRepository){
        return DefaultSessionService.builder()
                .sessionRepository(sessionRepository)
                .build();
    }
}
