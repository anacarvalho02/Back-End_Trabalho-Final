package br.com.biblioteca2026.repository;

import br.com.biblioteca2026.model.Emprestimo;
import br.com.biblioteca2026.model.Livro;
import br.com.biblioteca2026.model.Membro;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EmprestimoRepository extends JpaRepository<Emprestimo, Long> {

    // Regra 1: conta empréstimos ativos do usuário
    long countByMembroAndStatus(Membro membro, Emprestimo.Status status);

    // Regra 2: verifica se o livro já tem empréstimo ativo
    boolean existsByLivroAndStatus(Livro livro, Emprestimo.Status status);

    // Busca empréstimos por usuário
    List<Emprestimo> findByMembro(Membro membro);

    // Busca empréstimos ativos por usuário
    List<Emprestimo> findByMembroAndStatus(Membro membro, Emprestimo.Status status);
}
