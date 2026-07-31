package fr.esgi.kanban.tache.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "developpeurservice")
public interface DeveloppeurClient {
    @GetMapping("/api/developpeurs/{id}")
    ResponseEntity<Void> getDeveloppeur(@PathVariable("id") Long id);
}
