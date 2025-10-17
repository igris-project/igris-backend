package com.datamonki.igris.usuario.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.datamonki.igris.usuario.model.Usuario;
import com.datamonki.igris.usuario.model.UsuarioPerfil;

@Repository
public interface UsuarioPerfilRepository extends JpaRepository<UsuarioPerfil, Integer> {

	// Buscar usuários por nome de perfil
	@Query("SELECT up.usuario FROM UsuarioPerfil up WHERE up.perfil.nome = :perfilNome")
	List<Usuario> findUsuarioByPerfilNome(String perfilNome);

	// Buscar perfis por login de usuário
	List<UsuarioPerfil> findByUsuarioLogin(String login);

	@Query("SELECT up FROM UsuarioPerfil up " + "WHERE up.usuario.login = :login " + "AND up.ativo = true "
			+ "AND up.perfil.idPerfil != 4")
	List<UsuarioPerfil> findPerfisAtivosByUsuarioLogin(@Param("login") String login);

	@Query("SELECT up.usuario FROM UsuarioPerfil up " + "WHERE up.instituicao.idInstituicao = :idInstituicao "
			+ "AND up.ativo = false")
	List<Usuario> findUsuariosInativosPorInstituicao(@Param("idInstituicao") Integer idInstituicao);

	@Query("SELECT up.usuario FROM UsuarioPerfil up " + "WHERE up.instituicao.idInstituicao = :idInstituicao "
			+ "AND up.perfil.nome = :nomePerfil " + "AND up.ativo = false")
	List<Usuario> findUsuariosInativosPorInstituicaoEPerfil(@Param("idInstituicao") Integer idInstituicao,
			@Param("nomePerfil") String nomePerfil);
	
	// Buscar perfil único por login do usuário, nome do perfil e ID da instituição
	Optional<UsuarioPerfil> findByUsuarioLoginAndPerfilNomeAndInstituicaoIdInstituicao(String login, String perfilNome,
			Integer idInstituicao);

	Boolean existsByEmailUsuario(String emailUsuario);

	Optional<UsuarioPerfil> findByUsuarioLoginAndPerfilNomeAndInstituicaoIdInstituicaoAndAtivoTrue(String login,
			String perfil, Integer idInstituicao);

	boolean existsByUsuarioIdUsuarioAndPerfilNomeAndInstituicaoIdInstituicaoAndAtivoTrue(Integer idUsuario,
			String perfil, Integer idInstituicao);

}
