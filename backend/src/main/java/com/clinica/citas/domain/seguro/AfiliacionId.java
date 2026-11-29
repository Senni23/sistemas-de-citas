package com.clinica.citas.domain.seguro;

import com.clinica.citas.domain.shared.DomainException;

/** Identificador de una afiliacion al seguro. */
public record AfiliacionId(Long valor) {

    public AfiliacionId {
        if (valor == null || valor <= 0) {
            throw new DomainException("El identificador de la afiliacion no es valido");
        }
    }
}
