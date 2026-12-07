package br.com.operadora.ticket;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface ChamadoRepository extends JpaRepository<Chamado, Long> { List<Chamado> findTop50ByPendenteEnvioTrueOrderByIdAsc(); }
