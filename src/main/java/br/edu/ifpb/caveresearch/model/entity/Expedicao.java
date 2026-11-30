package br.edu.ifpb.caveresearch.model.entity;

import br.edu.ifpb.caveresearch.model.enums.SituacaoExpedicao;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.BatchSize;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "tb_expedicao")
public class Expedicao {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_expedicao", nullable = false)
    private Long idExpedicao;

    @Column(name = "codigo_expedicao", nullable = false, unique = true, length = 50)
    private String codigo;

    @Column(name = "titulo", nullable = false, length = 100)
    private String titulo;

    @Column(name = "objetivo", nullable = false, length = 500)
    private String objetivo;

    @Column(name = "inicio_previsto", nullable = false)
    private LocalDateTime inicioPrevisto;

    @Column(name = "termino_previsto", nullable = false)
    private LocalDateTime terminoPrevisto;

    @Column(name = "orcamento_aprovado", nullable = false, precision = 10, scale = 2)
    private BigDecimal orcamentoAprovado;

    @Column(name = "custo_realizado", nullable = false, precision = 10, scale = 2)
    private BigDecimal custoRealizado;

    @Column(name = "quantidade_maxima_participantes", nullable = false)
    private Integer quantidadeMaximaParticipantes;

    @Enumerated(EnumType.STRING)
    @Column(name = "situacao", nullable = false)
    private SituacaoExpedicao situacao;

    @Column(name = "cancelamento_emergencial", nullable = false)
    private boolean cancelamentoEmergencial;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_caverna", nullable = false)
    private Caverna caverna;

    @Builder.Default
    @BatchSize(size = 32)
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "tb_expedicao_setor_pesquisa",
            joinColumns = @JoinColumn(name = "id_expedicao"),
            inverseJoinColumns = @JoinColumn(name = "id_setor")
    )
    private List<SetorPesquisa> setores = new ArrayList<>();

    @OneToOne(mappedBy = "expedicao", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true, optional = false)
    private PlanoSeguranca planoSeguranca;

    @OneToOne(mappedBy = "expedicao", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    private AutorizacaoAmbiental autorizacaoAmbiental;

    @OneToOne(mappedBy = "expedicao", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    private RelatorioFinal relatorioFinal;

    @Builder.Default
    @OneToMany(mappedBy = "expedicao", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ParticipacaoExpedicao> participacoes = new ArrayList<>();

    @Builder.Default
    @OneToMany(mappedBy = "expedicao", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ColetaCientifica> coletas = new ArrayList<>();

    @Builder.Default
    @OneToMany(mappedBy = "expedicao", fetch = FetchType.LAZY)
    private List<MovimentacaoEquipamento> movimentacoesEquipamento = new ArrayList<>();

    public void addSetor(SetorPesquisa setor) {
        if (setor != null && this.setores != null) {
            if (!this.setores.contains(setor)) {
                this.setores.add(setor);
            }
            if (setor.getExpedicoes() != null && !setor.getExpedicoes().contains(this)) {
                setor.getExpedicoes().add(this);
            }
        }
    }

    public void addPlanoSeguranca(PlanoSeguranca planoSeguranca) {
        if (planoSeguranca != null) {
            this.planoSeguranca = planoSeguranca;
            planoSeguranca.setExpedicao(this);
        }
    }

    public void addAutorizacaoAmbiental(AutorizacaoAmbiental autorizacaoAmbiental) {
        if (autorizacaoAmbiental != null) {
            this.autorizacaoAmbiental = autorizacaoAmbiental;
            autorizacaoAmbiental.setExpedicao(this);
        }
    }

    public void addRelatorioFinal(RelatorioFinal relatorioFinal) {
        if (relatorioFinal != null) {
            this.relatorioFinal = relatorioFinal;
            relatorioFinal.setExpedicao(this);
        }
    }

    public void addParticipacao(ParticipacaoExpedicao participacao) {
        if (participacao != null && this.participacoes != null) {
            this.participacoes.add(participacao);
            participacao.setExpedicao(this);
        }
    }

    public void addColeta(ColetaCientifica coleta) {
        if (coleta != null && this.coletas != null) {
            this.coletas.add(coleta);
            coleta.setExpedicao(this);
        }
    }

    public void addMovimentacaoEquipamento(MovimentacaoEquipamento movimentacao) {
        if (movimentacao != null && this.movimentacoesEquipamento != null) {
            this.movimentacoesEquipamento.add(movimentacao);
            movimentacao.setExpedicao(this);
        }
    }
}
