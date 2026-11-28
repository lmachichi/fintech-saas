./mvnw -DskipTests compile
==========================
Cette commande vérifie la compilation sans lancer les tests automatisés.

Maintenant, compile le backend
==============================
./mvnw -DskipTests clean compile


& "C:\Users\TON_UTILISATEUR\AppData\Local\Android\Sdk\platform-tools\adb.exe" version
adb devices
adb pair 192.168.1.15:37123
adb connect 192.168.1.15:43821

Ajouter ADB au PATH de Git Bash
echo 'export PATH="$PATH:/c/Users/$USERNAME/AppData/Local/Android/Sdk/platform-tools"' >> ~/.bashrc
source ~/.bashrc
