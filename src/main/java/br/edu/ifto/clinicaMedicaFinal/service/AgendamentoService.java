package br.edu.ifto.clinicaMedicaFinal.service;

import br.edu.ifto.clinicaMedicaFinal.model.*;
import br.edu.ifto.clinicaMedicaFinal.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class AgendamentoService {

    private final AgendamentoRepository agendamentoRepository;
    private final HorarioAgendaRepository horarioRepository;
    private final PacienteRepository pacienteRepository;
    private final MedicoRepository medicoRepository;

    public AgendamentoService(AgendamentoRepository agendamentoRepository, HorarioAgendaRepository horarioRepository,
                              PacienteRepository pacienteRepository, MedicoRepository medicoRepository) {
        this.agendamentoRepository = agendamentoRepository;
        this.horarioRepository = horarioRepository;
        this.pacienteRepository = pacienteRepository;
        this.medicoRepository = medicoRepository;
    }

    public List<Agendamento> listarPorUsuarioLogado(Usuario usuario, StatusAgendamento statusFiltro) {
        if (usuario.getPerfil() == Perfil.PACIENTE) {
            Paciente p = pacienteRepository.findByUsuarioLogin(usuario.getLogin()).orElseThrow();
            return agendamentoRepository.findByPacienteIdOrderByHorarioAgendaDataHoraDesc(p.getId());
        }
        if (usuario.getPerfil() == Perfil.MEDICO) {
            Medico m = medicoRepository.findByUsuarioLogin(usuario.getLogin()).orElseThrow();
            return agendamentoRepository.findByHorarioAgendaMedicoIdOrderByHorarioAgendaDataHoraDesc(m.getId());
        }
        if (statusFiltro != null) {
            return agendamentoRepository.findByStatusOrderByHorarioAgendaDataHoraDesc(statusFiltro);
        }
        return agendamentoRepository.findAllByOrderByHorarioAgendaDataHoraDesc();
    }

    @Transactional
    public void agendar(Long horarioId, Long pacienteId) {
        HorarioAgenda horario = horarioRepository.findById(horarioId)
                .orElseThrow(() -> new RuntimeException("Horário não encontrado."));

        if (!horario.isDisponivel()) {
            throw new RuntimeException("Este horário já foi reservado por outro paciente.");
        }

        Paciente paciente = pacienteRepository.findById(pacienteId)
                .orElseThrow(() -> new RuntimeException("Paciente não encontrado."));

        horario.setDisponivel(false);
        horarioRepository.save(horario);

        Agendamento agendamento = new Agendamento();
        agendamento.setHorarioAgenda(horario);
        agendamento.setPaciente(paciente);
        agendamento.setStatus(StatusAgendamento.AGENDADO);
        agendamentoRepository.save(agendamento);
    }

    @Transactional
    public void confirmarPresenca(Long agendamentoId) {
        Agendamento agendamento = agendamentoRepository.findById(agendamentoId)
                .orElseThrow(() -> new RuntimeException("Agendamento não encontrado."));

        if (agendamento.getStatus() != StatusAgendamento.AGENDADO) {
            throw new RuntimeException("Apenas agendamentos com status AGENDADO podem ser confirmados.");
        }
        agendamento.setStatus(StatusAgendamento.CONFIRMADO);
        agendamentoRepository.save(agendamento);
    }

    @Transactional
    public void cancelar(Long agendamentoId, Usuario usuarioLogado) {
        Agendamento agendamento = agendamentoRepository.findById(agendamentoId)
                .orElseThrow(() -> new RuntimeException("Agendamento não encontrado."));

        if (usuarioLogado.getPerfil() == Perfil.PACIENTE &&
                !agendamento.getPaciente().getUsuario().getLogin().equals(usuarioLogado.getLogin())) {
            throw new RuntimeException("Você não tem permissão para cancelar este agendamento.");
        }

        if (agendamento.getStatus() == StatusAgendamento.REALIZADO) {
            throw new RuntimeException("Não é possível cancelar uma consulta já realizada.");
        }

        agendamento.setStatus(StatusAgendamento.CANCELADO);
        agendamentoRepository.save(agendamento);

        HorarioAgenda horario = agendamento.getHorarioAgenda();
        horario.setDisponivel(true);
        horarioRepository.save(horario);
    }
}