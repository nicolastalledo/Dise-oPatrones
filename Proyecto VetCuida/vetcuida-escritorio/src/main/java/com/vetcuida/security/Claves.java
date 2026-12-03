package com.vetcuida.security;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Componente de claves.
 */
public final class Claves {

    /** Generador criptografico compartido, seguro para uso concurrente. */
    private static final SecureRandom GENERADOR_SAL = new SecureRandom();

    /**
     * Valor de bits clave 256.
     */
    private static final int BITS_CLAVE_256 = 256;

    /**
     * Valor de iteraciones pbkdf2 120000.
     */
    private static final int ITERACIONES_PBKDF2_120000 = 120000;

    /**
     * Valor de limite sal 16.
     */
    private static final int LIMITE_SAL_16 = 16;

    /**
     * Inicializa las dependencias y el estado del componente.
     */
    private Claves() {
    }

    /**
     * Ejecuta la operacion de crear.
     * @param clave Clave
     * @return resultado de la operacion
     */
    public static String crear(final char[] clave) {
        byte[] sal = new byte[LIMITE_SAL_16];
        GENERADOR_SAL.nextBytes(sal);
        return Base64.getEncoder().encodeToString(sal) + ":" + Base64
                .getEncoder().encodeToString(derivar(clave, sal));
    }

    /**
     * Ejecuta la operacion de coincide.
     * @param clave Clave
     * @param hash Hash
     * @return resultado de la operacion
     */
    public static boolean coincide(final char[] clave, final String hash) {
        try {
            String[] p = hash.split(":");
            return MessageDigest.isEqual(derivar(clave, Base64.getDecoder()
                    .decode(p[0])), Base64.getDecoder().decode(p[1]));
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    /**
     * Ejecuta la operacion de derivar.
     * @param clave Clave
     * @param sal Sal
     * @return resultado de la operacion
     */
    private static byte[] derivar(final char[] clave, final byte[] sal) {
        PBEKeySpec spec = new PBEKeySpec(clave, sal,
                ITERACIONES_PBKDF2_120000, BITS_CLAVE_256);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        } finally {
            spec.clearPassword();
        }
    }
}

