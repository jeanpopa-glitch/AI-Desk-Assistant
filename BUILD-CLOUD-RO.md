# Compilare APK în cloud (fără Android Studio pe Windows 10 32-bit)

Windows 10 pe 32 de biți nu este o platformă potrivită pentru Android Studio modern. Acest proiect include un flux GitHub Actions care compilează APK-ul pe un runner Ubuntu în cloud.

## Pași
1. Creează sau autentifică-te într-un cont GitHub.
2. Creează un repository nou, de exemplu `AI-Desk-Assistant`.
3. Încarcă în repository conținutul acestui folder (folderul `AIDeskAssistant`, nu arhiva ZIP).
4. În GitHub, deschide fila **Actions** și activează Actions dacă ți se cere.
5. Alege fluxul **Build AI Desk Assistant APK**.
6. Apasă **Run workflow** și confirmă cu butonul verde.
7. După terminarea compilării, deschide rularea și descarcă artefactul **AI-Desk-Assistant-debug-APK**.
8. Extrage arhiva descărcată; fișierul APK poate fi transferat pe Samsung Galaxy A53 și instalat.

## Limitări importante ale prototipului
- Acest flux compilează prototipul Android existent; nu adaugă automat conectarea la OpenAI.
- Comenzile vocale locale și previzualizarea/captura camerei sunt prototipale. Analiza imaginilor de către AI și conversația GPT nu sunt încă implementate.
- Ascultarea continuă de tip wake-word nu este garantată în fundal de Android; prototipul ascultă cât timp aplicația este deschisă și sistemul permite recunoașterea vocală.
- APK-ul rezultat din acest flux este un APK debug, destinat testării, nu o versiune publicată în Play Store.
