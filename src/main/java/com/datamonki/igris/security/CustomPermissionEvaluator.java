// Nenhuma alteração necessária, código parece correto para a validação simples de authority.
package com.datamonki.igris.security;

import java.io.Serializable;

import org.springframework.security.access.PermissionEvaluator;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

public class CustomPermissionEvaluator implements PermissionEvaluator {

	/**
	 * Avalia permissão baseada na authority/role do usuário.
	 */
	@Override
	public boolean hasPermission(Authentication authentication, Object targetDomainObject, Object permission) {
		if (authentication == null || !authentication.isAuthenticated() || permission == null) {
			return false;
		}
		// Verifica se a lista de authorities do usuário contém a permissão (String)
		return authentication.getAuthorities().contains(new SimpleGrantedAuthority(permission.toString().toUpperCase()));
	}

	/**
	 * Avalia permissão baseada em ID/Tipo.
	 */
	@Override
	public boolean hasPermission(Authentication authentication, Serializable targetId, String targetType,
			Object permission) {
		return false;
	}
}
