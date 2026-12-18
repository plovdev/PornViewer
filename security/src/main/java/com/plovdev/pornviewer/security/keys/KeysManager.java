package com.plovdev.pornviewer.security.keys;

/**
 * Менеджер управления ключами.
 * Предоставляет доступ к необходимым приложению ключам.
 */
public interface KeysManager {
    void initKeysManager(byte[] pin);

    /**
     * Инициализирует ключи для каждого модуля, если они не созданы.
     */
    void initKeysIfNotExist();

    /**
     * Получает ключ для конкретного модуля.
     *
     * @param moduleId идентификатор модуля.
     * @return ключ конкретного модуля.
     */
    byte[] getKeyForModule(String moduleId);

    boolean verifyPin(byte[] pin);

    void updateAppPin(byte[] newPin);
}