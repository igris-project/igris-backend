package com.datamonki.igris.instituicao.service.impl;

import java.util.List;
import org.springframework.stereotype.Service;
import com.datamonki.igris.instituicao.service.CoordenacaoVinculoService;
import com.datamonki.igris.instituicao.repository.CoordenacaoVinculoRepository;
import com.datamonki.igris.instituicao.repository.CoordenacaoRepository;
import com.datamonki.igris.instituicao.repository.InstituicaoRepository;
import com.datamonki.igris.usuario.repository.UsuarioRepository;
import com.datamonki.igris.instituicao.model.CoordenacaoVinculo;
import com.datamonki.igris.instituicao.dto.CoordenacaoVinculoDto;
import com.datamonki.igris.instituicao.model.Coordenacao;
import com.datamonki.igris.instituicao.model.Instituicao;
import com.datamonki.igris.usuario.model.Usuario;
import com.datamonki.igris.common.exception.IdNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CoordenacaoVinculoServiceImpl implements CoordenacaoVinculoService {

    @Autowired
    private CoordenacaoVinculoRepository coordenacaoVinculoRepository;
    
    @Autowired
    private UsuarioRepository usuarioRepository;
    
    @Autowired
    private CoordenacaoRepository coordenacaoRepository;
    
    @Autowired
    private InstituicaoRepository instituicaoRepository;

    @Override
    @Transactional
    public CoordenacaoVinculo createVinculo(CoordenacaoVinculoDto dto) {
        Usuario usuario = usuarioRepository.findById(dto.idUsuario())
                .orElseThrow(() -> new IdNotFoundException("Usuário não encontrado: " + dto.idUsuario()));
                
        Coordenacao coordenacao = coordenacaoRepository.findById(dto.idCoordenacao())
                .orElseThrow(() -> new IdNotFoundException("Coordenação não encontrada: " + dto.idCoordenacao()));
                
        Instituicao instituicao = instituicaoRepository.findById(dto.idInstituicao())
                .orElseThrow(() -> new IdNotFoundException("Instituição não encontrada: " + dto.idInstituicao()));

        CoordenacaoVinculo vinculo = new CoordenacaoVinculo();
        vinculo.setUsuario(usuario);
        vinculo.setCoordenacao(coordenacao);
        vinculo.setInstituicao(instituicao);
        vinculo.setPrioridade(dto.prioridade() != null ? dto.prioridade() : 1);
        
        return coordenacaoVinculoRepository.save(vinculo);
    }

    @Override
    @Transactional
    public CoordenacaoVinculo deleteVinculo(Integer idVinculo) {
        CoordenacaoVinculo vinculo = coordenacaoVinculoRepository.findById(idVinculo)
                .orElseThrow(() -> new IdNotFoundException("Vínculo não encontrado: " + idVinculo));
        coordenacaoVinculoRepository.delete(vinculo);
        return vinculo;
    }

    @Override
    public List<CoordenacaoVinculo> getVinculosByUsuario(Long idUsuario) {
        return coordenacaoVinculoRepository.findByIdUsuario(idUsuario);
    }

    @Override
    public List<CoordenacaoVinculo> getVinculosByCoordenacao(Integer idCoordenacao) {
        return coordenacaoVinculoRepository.findByIdCoordenacao(idCoordenacao);
    }

    @Override
    public List<CoordenacaoVinculo> getVinculosByInstituicao(Integer idInstituicao) {
        return coordenacaoVinculoRepository.findByIdInstituicao(idInstituicao);
    }
}
