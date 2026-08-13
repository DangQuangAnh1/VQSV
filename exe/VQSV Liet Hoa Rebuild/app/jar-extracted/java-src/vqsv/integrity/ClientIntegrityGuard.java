/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  java.util.HexFormat
 */
package vqsv.integrity;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import vqsv.integrity.OfficialStarterPetDefinition;

public final class ClientIntegrityGuard {
    private static final IntegrityEntry[] TRUSTED_ENTRIES = new IntegrityEntry[]{new IntegrityEntry("/vqsv/data/unified/pet-growth/unified-pet-growth-v4/profiles.csv", "d0196dcbacc4bef944dee565e3626da2bfb0e8e9cc444e224320d7cea6a59a92"), new IntegrityEntry("/vqsv/data/unified/pet-growth/unified-pet-growth-v4/db.mid", "0249ac4b040c4e6c7b1e9b6b521f6646f30e2ca1172d90395f6f297c94397fe5"), new IntegrityEntry("/vqsv/data/unified/rainbow-pets/unified-rainbow-pet-v3/pets.tsv", "d99cbadb47293bfd4dce9fd2f3f1c3f74c18ab9065e0ba430b9e3e2ea601bab1"), new IntegrityEntry("/vqsv/game/VqsvSourceStoryState.class", "564912507cce974dc3c8b11307307e1083e33e2d7473bdad3c35710b80669152"), new IntegrityEntry("/vqsv/integrity/OfficialStarterPetDefinition.class", "886dc43ea5248573477f147fe97d93ac95599ac43fe54528f0df513734d90a13")};

    private ClientIntegrityGuard() {
    }

    public static void verifyOrThrow() {
        ClientIntegrityGuard.verify(ClientIntegrityGuard.class::getResourceAsStream, OfficialStarterPetDefinition.config());
    }

    static void verify(ResourceOpener resourceOpener, OfficialStarterPetDefinition.StarterConfig starterConfig) {
        ClientIntegrityGuard.requireOfficialStarter(starterConfig);
        for (IntegrityEntry integrityEntry : TRUSTED_ENTRIES) {
            String string = ClientIntegrityGuard.sha256(resourceOpener, integrityEntry.resourcePath());
            if (MessageDigest.isEqual(integrityEntry.expectedSha256().getBytes(StandardCharsets.US_ASCII), string.getBytes(StandardCharsets.US_ASCII))) continue;
            throw ClientIntegrityGuard.failure("Sai ch\u1eef k\u00fd th\u00e0nh ph\u1ea7n: " + ClientIntegrityGuard.displayName(integrityEntry.resourcePath()));
        }
    }

    private static void requireOfficialStarter(OfficialStarterPetDefinition.StarterConfig starterConfig) {
        if (starterConfig == null || starterConfig.slot() != 0 || starterConfig.speciesId() != 68 || starterConfig.level() != 7 || starterConfig.quality() != 2 || starterConfig.nature() != 2 || starterConfig.skillA() != 40 || starterConfig.skillB() != 45) {
            throw ClientIntegrityGuard.failure("C\u1ea5u h\u00ecnh Pet kh\u1edfi \u0111\u1ea7u kh\u00f4ng c\u00f2n nguy\u00ean b\u1ea3n.");
        }
    }

    private static String sha256(ResourceOpener resourceOpener, String string) {
        String string2;
        block11: {
            InputStream inputStream = resourceOpener.open(string);
            try {
                int n;
                if (inputStream == null) {
                    throw ClientIntegrityGuard.failure("Thi\u1ebfu th\u00e0nh ph\u1ea7n b\u1eaft bu\u1ed9c: " + ClientIntegrityGuard.displayName(string));
                }
                MessageDigest messageDigest = MessageDigest.getInstance("SHA-256");
                byte[] byArray = new byte[8192];
                while ((n = inputStream.read(byArray)) >= 0) {
                    if (n <= 0) continue;
                    messageDigest.update(byArray, 0, n);
                }
                string2 = HexFormat.of().formatHex(messageDigest.digest());
                if (inputStream == null) break block11;
            }
            catch (Throwable throwable) {
                try {
                    if (inputStream != null) {
                        try {
                            inputStream.close();
                        }
                        catch (Throwable throwable2) {
                            throwable.addSuppressed(throwable2);
                        }
                    }
                    throw throwable;
                }
                catch (IOException iOException) {
                    throw ClientIntegrityGuard.failure("Kh\u00f4ng th\u1ec3 \u0111\u1ecdc th\u00e0nh ph\u1ea7n: " + ClientIntegrityGuard.displayName(string), iOException);
                }
                catch (NoSuchAlgorithmException noSuchAlgorithmException) {
                    throw ClientIntegrityGuard.failure("M\u00e1y Java kh\u00f4ng h\u1ed7 tr\u1ee3 SHA-256.", noSuchAlgorithmException);
                }
            }
            inputStream.close();
        }
        return string2;
    }

    private static String displayName(String string) {
        int n = string.lastIndexOf(47);
        return n < 0 ? string : string.substring(n + 1);
    }

    private static IntegrityException failure(String string) {
        return new IntegrityException(string);
    }

    private static IntegrityException failure(String string, Throwable throwable) {
        return new IntegrityException(string, throwable);
    }

    @FunctionalInterface
    static interface ResourceOpener {
        public InputStream open(String var1) throws IOException;
    }

    private record IntegrityEntry(String resourcePath, String expectedSha256) {
    }

    public static final class IntegrityException
    extends IllegalStateException {
        private IntegrityException(String string) {
            super(string);
        }

        private IntegrityException(String string, Throwable throwable) {
            super(string, throwable);
        }
    }
}

