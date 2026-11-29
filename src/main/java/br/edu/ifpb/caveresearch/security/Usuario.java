package br.edu.ifpb.caveresearch.security;

import jakarta.persistence.*;

@Entity
@Table(name = "tb_usuario")
public class Usuario {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 100)
    private String login;
    @Column(nullable = false)
    private String senha;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20)
    private Perfil perfil;
    @Column(nullable = false)
    private boolean ativo = true;
    @Column(nullable = false)
    private long tokenVersion = 0;

    protected Usuario() { }
    public Usuario(String login, String senha, Perfil perfil) {
        this.login = login;
        this.senha = senha;
        this.perfil = perfil;
    }
    public Long getId() { return id; }
    public String getLogin() { return login; }
    public String getSenha() { return senha; }
    public Perfil getPerfil() { return perfil; }
    public boolean isAtivo() { return ativo; }
    public long getTokenVersion() { return tokenVersion; }

    public void setPerfil(Perfil perfil) {
        if (this.perfil != perfil) {
            this.perfil = perfil;
            this.tokenVersion++;
        }
    }

    public void setAtivo(boolean ativo) {
        if (this.ativo != ativo) {
            this.ativo = ativo;
            this.tokenVersion++;
        }
    }
}
