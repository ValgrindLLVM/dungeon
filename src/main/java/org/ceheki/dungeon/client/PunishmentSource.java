package org.ceheki.dungeon.client;

import org.ceheki.dungeon.backend.Waveform;

public enum PunishmentSource {
    Heartbeat,
    Velocity,
    Environment,
    Altitude,
    Damage;

    public Waveform toWaveform() {
        return switch (this) {
            case Damage -> Waveform.QUICK_RUB;
            case Environment -> Waveform.BREATHING;
            case Heartbeat -> Waveform.HEARTBEAT;
            case Velocity -> Waveform.COMPRESS;
            case Altitude -> Waveform.RAINFALL;
        };
    }
}
