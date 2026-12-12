package br.edu.ifto.clinicaMedicaFinal.service;

import br.edu.ifto.clinicaMedicaFinal.model.HistoricoValor;
import br.edu.ifto.clinicaMedicaFinal.model.Medico;
import br.edu.ifto.clinicaMedicaFinal.model.Perfil;
import br.edu.ifto.clinicaMedicaFinal.repository.HistoricoValorRepository;
import br.edu.ifto.clinicaMedicaFinal.repository.MedicoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class MedicoService {

    @Autowired
    private MedicoRepository medicoRepository;

    @Autowired
    private HistoricoValorRepository historicoValorRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public List<Medico> listarTodos() {
        return medicoRepository.findAll();
    }

    public List<Medico> buscar(String termo) {
        if (termo == null || termo.isBlank()) {
            return medicoRepository.findAll();
        }
        return medicoRepository.findByNomeContainingIgnoreCaseOrEspecialidadeContainingIgnoreCase(termo, termo);
    }

    public Medico buscarPorId(Long id) {
        return medicoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Médico não encontrado"));
    }

    public Medico buscarPorLogin(String login) {
        return medicoRepository.findByUsuarioLogin(login)
                .orElseThrow(() -> new IllegalArgumentException("Médico não encontrado para o usuário logado"));
    }

    @Transactional
    public Medico salvar(Medico medico) {
        if (medico.getId() == null) {
            medico.getUsuario().setSenha(passwordEncoder.encode(medico.getUsuario().getSenha()));
            medico.getUsuario().setPerfil(Perfil.MEDICO);
            Medico salvo = medicoRepository.save(medico);

            HistoricoValor historico = new HistoricoValor();
            historico.setMedico(salvo);
            historico.setValor(salvo.getValorConsulta());
            historico.setDataInicioVigencia(LocalDateTime.now());
            historicoValorRepository.save(historico);

            return salvo;
        } else {
            Medico existente = buscarPorId(medico.getId());

            BigDecimal valorAntigo = existente.getValorConsulta();
            BigDecimal valorNovo = medico.getValorConsulta();

            existente.setNome(medico.getNome());
            existente.setCrm(medico.getCrm());
            existente.setEspecialidade(medico.getEspecialidade());
            existente.setValorConsulta(valorNovo);

            // Se o valor da consulta foi alterado, encerra a vigência anterior e abre uma nova
            if (valorNovo != null && (valorAntigo == null || valorAntigo.compareTo(valorNovo) != 0)) {
                historicoValorRepository
                        .findFirstByMedicoIdAndDataFimVigenciaIsNullOrderByDataInicioVigenciaDesc(existente.getId())
                        .ifPresent(atual -> {
                            atual.setDataFimVigencia(LocalDateTime.now());
                            historicoValorRepository.save(atual);
                        });

                HistoricoValor novoHistorico = new HistoricoValor();
                novoHistorico.setMedico(existente);
                novoHistorico.setValor(valorNovo);
                novoHistorico.setDataInicioVigencia(LocalDateTime.now());
                historicoValorRepository.save(novoHistorico);
            }

            return medicoRepository.save(existente);
        }
    }

    @Transactional
    public void excluir(Long id) {
        medicoRepository.deleteById(id);
    }
}
