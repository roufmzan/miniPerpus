package com.kelaspvd.miniperpus.service;

/**
 * Mengatur sumber data aktif aplikasi antara Mode Simulasi (Frontend Standalone)
 * dan Mode MySQL (Integrasi Backend DAO).
 */
public class ServiceLocator {

    private static final MockPerpusService MOCK_SERVICE = new MockPerpusService();
    private static final JdbcPerpusService JDBC_SERVICE = new JdbcPerpusService();

    private static boolean modeSimulasi = true;

    public static PerpusService get() {
        return modeSimulasi ? MOCK_SERVICE : JDBC_SERVICE;
    }

    public static boolean isModeSimulasi() {
        return modeSimulasi;
    }

    public static void pakaiModeSimulasi() {
        modeSimulasi = true;
    }

    public static void pakaiModeDatabase() {
        modeSimulasi = false;
    }
}
