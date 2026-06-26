package br.com.biblioteca2026.services;

import br.com.biblioteca2026.exceptions.RequisicaoInvalidaException;
import br.com.biblioteca2026.model.Membro;
import br.com.biblioteca2026.repository.MembroRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MembroService {

    private final MembroRepository membroRepository;

    @Autowired
    public MembroService(MembroRepository membroRepository) {
        this.membroRepository = membroRepository;
    }

    public List<Membro> buscarTodos() {
        return membroRepository.findAll();
    }

    public Membro buscarPorId(Long id) {
        return membroRepository.findById(id)
                .orElseThrow(() -> new RequisicaoInvalidaException("Usuário não encontrado com ID: " + id));
    }

    public Membro criar(Membro membro) {
        validar(membro);
        membro.setId(null);
        return membroRepository.save(membro);
    }

    public Membro atualizar(Membro membro) {
        if (membro.getId() == null)
            throw new RequisicaoInvalidaException("O ID é obrigatório para atualização.");
        buscarPorId(membro.getId());
        validar(membro);
        return membroRepository.save(membro);
    }

    public void deletar(Long id) {
        buscarPorId(id);
        membroRepository.deleteById(id);
    }

    private void validar(Membro membro) {
        if (membro.getNome() == null || membro.getNome().isBlank())
            throw new RequisicaoInvalidaException("O nome do usuário é obrigatório.");
        if (membro.getEmail() == null || membro.getEmail().isBlank())
            throw new RequisicaoInvalidaException("O e-mail do usuário é obrigatório.");
    }
}
