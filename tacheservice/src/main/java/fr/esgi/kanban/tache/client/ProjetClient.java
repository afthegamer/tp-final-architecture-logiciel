package fr.esgi.kanban.tache.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "projetservice")
public interface ProjetClient {
    @GetMapping("/api/projets/{id}")
    ResponseEntity<Void> getProjet(@PathVariable("id") Long id);
}
