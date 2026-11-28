$ ipconfig
===========
Windows IP Configuration

Wireless LAN adapter Local Area Connection* 1:

Media State . . . . . . . . . . . : Media disconnected
Connection-specific DNS Suffix  . :

Wireless LAN adapter Local Area Connection* 2:

Connection-specific DNS Suffix  . :
Link-local IPv6 Address . . . . . : fe80::b744:4f45:51f5:2794%16
IPv4 Address. . . . . . . . . . . : 192.168.137.1
Subnet Mask . . . . . . . . . . . : 255.255.255.0
Default Gateway . . . . . . . . . :

Wireless LAN adapter WiFi:

Connection-specific DNS Suffix  . :
IPv6 Address. . . . . . . . . . . : 2804:7f0:9742:8b64:5571:bc4f:cfc3:d47e
Temporary IPv6 Address. . . . . . : 2804:7f0:9742:8b64:9543:fff3:cb2f:6aa4
Link-local IPv6 Address . . . . . : fe80::c836:d72:d899:ae53%5
IPv4 Address. . . . . . . . . . . : 192.168.15.5
Subnet Mask . . . . . . . . . . . : 255.255.255.0
Default Gateway . . . . . . . . . : fe80::7ae9:cfff:feda:95e0%5
192.168.15.1

Ethernet adapter Bluetooth Network Connection:

Media State . . . . . . . . . . . : Media disconnected
Connection-specific DNS Suffix  . :

Ethernet adapter Ethernet:

Media State . . . . . . . . . . . : Media disconnected
Connection-specific DNS Suffix  . :

Ethernet adapter vEthernet (WSL (Hyper-V firewall)):

Connection-specific DNS Suffix  . :
Link-local IPv6 Address . . . . . : fe80::1cbb:a469:f5b6:500c%39
IPv4 Address. . . . . . . . . . . : 172.22.96.1
Subnet Mask . . . . . . . . . . . : 255.255.240.0
Default Gateway . . . . . . . . . :

Démarrer correctement ton serveur frontend
==========================================
cd frontend
npx http-server -a 192.168.15.5 -p 5500

Démarrer un serveur HTTP local
==============================
npx --yes http-server frontend -p 5500
redémarrer :
npx --yes http-server frontend -p 5500

npx --yes http-server ./frontend -p 5500 -a 127.0.0.1
http://localhost:5500/pages/dashboard.html

Démarrer correctement ton serveur frontend
cd frontend
http-server -a 192.168.15.5 -p 5500