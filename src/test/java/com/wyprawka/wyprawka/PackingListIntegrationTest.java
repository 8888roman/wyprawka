package com.wyprawka.wyprawka;

import com.wyprawka.wyprawka.dto.ItemDto;
import com.wyprawka.wyprawka.dto.PackingListDto;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class PackingListIntegrationTest {

    @LocalServerPort
    private int port;

    // use plain RestTemplate in this integration test
    private RestTemplate restTemplate = new RestTemplate();

    @Test
    public void createAndGetSharedList() {
        PackingListDto dto = new PackingListDto();
        dto.setTitle("Wyprawka dla Adasia");
        ItemDto item = new ItemDto();
        item.setName("Pampersy");
        item.setQuantity(10);
        dto.setItems(Collections.singletonList(item));

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<PackingListDto> request = new HttpEntity<>(dto, headers);

        ResponseEntity<PackingListDto> createResponse = restTemplate.postForEntity("http://localhost:" + port + "/api/lists", request, PackingListDto.class);
        assertThat(createResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        PackingListDto created = createResponse.getBody();
        assertThat(created).isNotNull();
        assertThat(created.getShareToken()).isNotBlank();

        ResponseEntity<PackingListDto> publicResponse = restTemplate.getForEntity("http://localhost:" + port + "/lists/shared/" + created.getShareToken(), PackingListDto.class);
        assertThat(publicResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        PackingListDto fetched = publicResponse.getBody();
        assertThat(fetched).isNotNull();
        assertThat(fetched.getTitle()).isEqualTo("Wyprawka dla Adasia");
        assertThat(fetched.getItems()).hasSize(1);
        assertThat(fetched.getItems().get(0).getName()).isEqualTo("Pampersy");
    }
}
