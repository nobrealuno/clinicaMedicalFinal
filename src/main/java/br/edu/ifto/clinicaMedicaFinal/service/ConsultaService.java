package br.edu.ifto.clinicaMedicaFinal.service;

import br.edu.ifto.clinicaMedicaFinal.model.*;
import br.edu.ifto.clinicaMedicaFinal.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class ConsultaService {

    private final ConsultaRepository consultaRepository;
    private final AgendamentoRepository agendamentoRepository;
    private final PacienteRepository pacienteRepository;
    private final MedicoRepository medicoRepository;

    public ConsultaService(ConsultaRepository consultaRepository, AgendamentoRepository agendamentoRepository,
                           PacienteRepository pacienteRepository, MedicoRepository medicoRepository) {
        this.consultaRepository = consultaRepository;
        this.agendamentoRepository = agendamentoRepository;
        this.pacienteRepository = pacienteRepository;
        this.medicoRepository = medicoRepository;
    }

    public List<Consulta> listarPorUsuarioLogado(Usuario usuario) {
        if (usuario.getPerfil() == Perfil.PACIENTE) {
            Paciente p = pacienteRepository.findByUsuarioLogin(usuario.getLogin()).orElseThrow();
            return consultaRepository.findByAgendamentoPacienteIdOrderByDataAtendimentoDesc(p.getId());
        }
        if (usuario.getPerfil() == Perfil.MEDICO) {
            Medico m = medicoRepository.findByUsuarioLogin(usuario.getLogin()).orElseThrow();
            return consultaRepository.findByAgendamentoHorarioAgendaMedicoIdOrderByDataAtendimentoDesc(m.getId());
        }
        return consultaRepository.findAllByOrderByDataAtendimentoDesc();
    }

    public Agendamento validarEBuscarAgendamentoParaConsulta(Long agendamentoId, Usuario medicoUsuario) {
        Agendamento agendamento = agendamentoRepository.findById(agendamentoId)
                .orElseThrow(() -> new RuntimeException("Agendamento não encontrado."));

        if (agendamento.getStatus() != StatusAgendamento.CONFIRMADO) {
            throw new RuntimeException("A consulta só pode ser registrada após a confirmação de presença do paciente.");
        }

        if (!agendamento.getHorarioAgenda().getMedico().getUsuario().getLogin().equals(medicoUsuario.getLogin())) {
            throw new RuntimeException("Este agendamento pertence a outro médico.");
        }
        return agendamento;
    }

    @Transactional
    public void registrarConsulta(Long agendamentoId, Consulta consulta, Usuario medicoUsuario) {
        Agendamento agendamento = validarEBuscarAgendamentoParaConsulta(agendamentoId, medicoUsuario);

        consulta.setAgendamento(agendamento);
        consulta.setValorCobrado(agendamento.getHorarioAgenda().getMedico().getValorConsulta());

        agendamento.setStatus(StatusAgendamento.REALIZADO);
        agendamentoRepository.save(agendamento);

        consultaRepository.save(consulta);
    }
}