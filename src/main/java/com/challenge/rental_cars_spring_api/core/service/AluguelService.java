package com.challenge.rental_cars_spring_api.core.service;

import com.challenge.rental_cars_spring_api.core.domain.Aluguel;
import com.challenge.rental_cars_spring_api.core.domain.Carro;
import com.challenge.rental_cars_spring_api.core.domain.Cliente;
import com.challenge.rental_cars_spring_api.infrastructure.repositories.AluguelRepository;
import com.challenge.rental_cars_spring_api.infrastructure.repositories.CarroRepository;
import com.challenge.rental_cars_spring_api.infrastructure.repositories.ClienteRepository;
import com.challenge.rental_cars_spring_api.core.queries.dtos.AluguelListagemDTO;
import com.challenge.rental_cars_spring_api.core.queries.dtos.AluguelListagemResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Transactional;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class AluguelService {

    private static final Logger logger = LoggerFactory.getLogger(AluguelService.class);
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");

    @Autowired
    private AluguelRepository aluguelRepository;

    @Autowired
    private CarroRepository carroRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    public void processRentReport(MultipartFile file) throws IOException {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.length() < 20) {
                    logger.warn("Linha do arquivo ignorada por ter tamanho inválido: {}", line);
                    continue;
                }

                String carroIdStr = line.substring(0, 2).trim();
                String clienteIdStr = line.substring(2, 4).trim();
                String dataAluguelStr = line.substring(4, 12).trim();
                String dataDevolucaoStr = line.substring(12, 20).trim();

                Long carroId = null;
                Long clienteId = null;
                LocalDate dataAluguel = null;
                LocalDate dataDevolucao = null;

                try {
                    carroId = Long.parseLong(carroIdStr);
                    clienteId = Long.parseLong(clienteIdStr);
                    dataAluguel = LocalDate.parse(dataAluguelStr, DATE_FORMATTER);
                    dataDevolucao = LocalDate.parse(dataDevolucaoStr, DATE_FORMATTER);
                } catch (NumberFormatException e) {
                    logger.warn("Erro ao converter IDs de carro ou cliente. Linha ignorada: {}", line);
                    continue;
                } catch (java.time.format.DateTimeParseException e) {
                    logger.warn("Erro ao converter datas. Linha ignorada: {}", line);
                    continue;
                }

                Optional<Carro> carroOpt = carroRepository.findById(carroId);
                Optional<Cliente> clienteOpt = clienteRepository.findById(clienteId);

                if (carroOpt.isEmpty()) {
                    logger.warn("ID do carro não encontrado: {}. Linha ignorada.", carroId);
                    continue;
                }

                if (clienteOpt.isEmpty()) {
                    logger.warn("ID do cliente não encontrado: {}. Linha ignorada.", clienteId);
                    continue;
                }

                Carro carro = carroOpt.get();
                Cliente cliente = clienteOpt.get();

                long diasAlugados = ChronoUnit.DAYS.between(dataAluguel, dataDevolucao);
                BigDecimal valorDiaria = carro.getVlrDiaria();
                BigDecimal valorTotal = valorDiaria.multiply(BigDecimal.valueOf(diasAlugados));

                Aluguel aluguel = new Aluguel();
                aluguel.setCarro(carro);
                aluguel.setCliente(cliente);
                aluguel.setDataAluguel(dataAluguel);
                aluguel.setDataDevolucao(dataDevolucao);
                aluguel.setValor(valorTotal);
                aluguel.setPago(false);

                aluguelRepository.save(aluguel);
            }
        }
    }

    @Transactional(readOnly = true)
    public AluguelListagemResponse listarAlugueis() {
        List<Aluguel> alugueis = aluguelRepository.findAll();
        List<AluguelListagemDTO> dtos = new ArrayList<>();
        BigDecimal valorTotalNaoPago = BigDecimal.ZERO;

        for (Aluguel aluguel : alugueis) {
            String telefone = aluguel.getCliente().getTelefone();
            String telefoneFormatado;

            if (telefone.length() == 11) {
                telefoneFormatado = String.format("+%s(%s)%s-%s",
                        telefone.substring(0, 2),
                        telefone.substring(2, 3),
                        telefone.substring(3, 7),
                        telefone.substring(7, 11));
            } else if (telefone.length() == 13) {
                telefoneFormatado = String.format("+%s(%s)%s-%s",
                        telefone.substring(0, 2),
                        telefone.substring(2, 4),
                        telefone.substring(4, 9),
                        telefone.substring(9, 13));
            } else {
                telefoneFormatado = telefone;
            }

            AluguelListagemDTO dto = new AluguelListagemDTO();
            dto.setDataAluguel(aluguel.getDataAluguel());
            dto.setModeloCarro(aluguel.getCarro().getModelo());
            dto.setKmCarro(aluguel.getCarro().getKm());
            dto.setNomeCliente(aluguel.getCliente().getNome());
            dto.setTelefoneCliente(telefoneFormatado);
            dto.setDataDevolucao(aluguel.getDataDevolucao());
            dto.setValor(aluguel.getValor());
            dto.setPago(aluguel.isPago() ? "SIM" : "NAO");

            dtos.add(dto);

            if (!aluguel.isPago()) {
                valorTotalNaoPago = valorTotalNaoPago.add(aluguel.getValor());
            }
        }

        return new AluguelListagemResponse(dtos, valorTotalNaoPago);
    }
}
