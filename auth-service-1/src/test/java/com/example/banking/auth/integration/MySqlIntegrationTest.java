package com.example.banking.auth.integration;
import org.junit.jupiter.api.Test;import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.boot.test.context.SpringBootTest;
@SpringBootTest
@EnabledIfEnvironmentVariable(named="RUN_MYSQL_IT",matches="true")
class MySqlIntegrationTest { @Test void applicationStartsAgainstConfiguredMySql() {} }
