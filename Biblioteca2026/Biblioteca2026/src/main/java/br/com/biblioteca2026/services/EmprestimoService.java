package br.com.biblioteca2026.services;

import br.com.biblioteca2026.exceptions.RequisicaoInvalidaException;
import br.com.biblioteca2026.model.Emprestimo;
import br.com.biblioteca2026.model.Livro;
import br.com.biblioteca2026.model.Membro;
import br.com.biblioteca2026.repository.EmprestimoRepository;
import br.com.biblioteca2026.repository.LivroRepository;
import br.com.biblioteca2026.repository.MembroRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class EmprestimoService {

    private static final int LIMITE_EMPRESTIMOS = 3;

    private final EmprestimoRepository emprestimoRepository;
    private final LivroRepository livroRepository;
    private final MembroRepository membroRepository;

    @Autowired
    public EmprestimoService(EmprestimoRepository emprestimoRepository,
                             LivroRepository livroRepository,
                             MembroRepository membroRepository) {
        this.emprestimoRepository = emprestimoRepository;
        this.livroRepository = livroRepository;
        this.membroRepository = membroRepository;
    }

    public List<Emprestimo> buscarTodos() {
        return emprestimoRepository.findAll();
    }

    public Emprestimo buscarPorId(Long id) {
        return emprestimoRepository.findById(id)
                .orElseThrow(() -> new RequisicaoInvalidaException("Empréstimo não encontrado com ID: " + id));
    }

    public List<Emprestimo> buscarPorMembro(Long membroId) {
        Membro membro = buscarMembro(membroId);
        return emprestimoRepository.findByMembro(membro);
    }

    public List<Emprestimo> buscarAtivosDoMembro(Long membroId) {
        Membro membro = buscarMembro(membroId);
        return emprestimoRepository.findByMembroAndStatus(membro, Emprestimo.Status.ATIVO);
    }

    @Transactional
    public Emprestimo realizarEmprestimo(Long membroId, Long livroId, LocalDate dataPrevistaDevolucao) {

        Membro membro = buscarMembro(membroId);
        Livro livro = buscarLivro(livroId);

        // ── Regra 1: limite de 3 empréstimos ativos por usuário ──────────────
        long emprestimosAtivos = emprestimoRepository
                .countByMembroAndStatus(membro, Emprestimo.Status.ATIVO);

        if (emprestimosAtivos >= LIMITE_EMPRESTIMOS) {
            throw new RequisicaoInvalidaException(
                    "O usuário já possui " + LIMITE_EMPRESTIMOS +
                    " empréstimos ativos. Devolva um livro antes de realizar um novo empréstimo.");
        }

        // ── Regra 2: livro deve estar disponível ──────────────────────────────
        if (!livro.getDisponivel()) {
            throw new RequisicaoInvalidaException(
                    "O livro '" + livro.getTitulo() + "' não está disponível para empréstimo.");
        }

        if (dataPrevistaDevolucao == null || dataPrevistaDevolucao.isBefore(LocalDate.now())) {
            throw new RequisicaoInvalidaException(
                    "A data prevista de devolução deve ser uma data futura.");
        }

        // Marca o livro como indisponível
        livro.setDisponivel(false);
        livroRepository.save(livro);

        // Cria o empréstimo
        Emprestimo emprestimo = new Emprestimo();
        emprestimo.setMembro(membro);
        emprestimo.setLivro(livro);
        emprestimo.setDataEmprestimo(LocalDate.now());
        emprestimo.setDataPrevistaDevolucao(dataPrevistaDevolucao);
        emprestimo.setStatus(Emprestimo.Status.ATIVO);

        return emprestimoRepository.save(emprestimo);
    }

    @Transactional
    public Emprestimo realizarDevolucao(Long emprestimoId) {

        Emprestimo emprestimo = buscarPorId(emprestimoId);

        if (emprestimo.getStatus() == Emprestimo.Status.DEVOLVIDO) {
            throw new RequisicaoInvalidaException("Este empréstimo já foi devolvido.");
        }

        // ── Regra 2: ao devolver, marca o livro como disponível novamente ─────
        Livro livro = emprestimo.getLivro();
        livro.setDisponivel(true);
        livroRepository.save(livro);

        // Fecha o empréstimo
        emprestimo.setStatus(Emprestimo.Status.DEVOLVIDO);
        emprestimo.setDataDevolucao(LocalDate.now());

        return emprestimoRepository.save(emprestimo);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private Membro buscarMembro(Long id) {
        return membroRepository.findById(id)
                .orElseThrow(() -> new RequisicaoInvalidaException("Usuário não encontrado com ID: " + id));
    }

    private Livro buscarLivro(Long id) {
        return livroRepository.findById(id)
                .orElseThrow(() -> new RequisicaoInvalidaException("Livro não encontrado com ID: " + id));
    }
}
