package com.challenge.rental_cars_spring_api.access;

import com.challenge.rental_cars_spring_api.core.queries.dtos.AluguelListagemResponse;
import com.challenge.rental_cars_spring_api.core.service.AluguelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import java.util.Map;
import org.springframework.http.HttpStatus;


@RestController
@RequestMapping("/alugueis")
public class AluguelController {

    @Autowired
    private AluguelService aluguelService;

    @PostMapping("/upload-report")
    public ResponseEntity<Map<String, String>> uploadRentReport(@RequestPart("file") MultipartFile file) {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Por favor, selecione um arquivo para uploadd."));
        }
        try {
            aluguelService.processRentReport(file);
            return ResponseEntity.ok().body(Map.of("message", "Arquivo processado com sucesso!"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("message", "Erro ao processar o arquivo: " + e.getMessage()));
        }
    }

    @GetMapping("/listagem-relatorio")
    public AluguelListagemResponse listarAlugueis() {
        return aluguelService.listarAlugueis();
    }
}