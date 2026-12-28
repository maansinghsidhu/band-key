# Política de Privacidade — BandKey (`com.northfield.bandkey`)

**Data de Vigência:** 28 de dezembro de 2026  
**Editor:** Northfield Software LTD (Desenvolvedor: Maani Singh)  
**Endereço Registrado:** 89 Queens Head Road, Birmingham, Reino Unido  
**Contato:** `maanindersinghsidhu@gmail.com`

## 1. Funcionamento Offline e Sem Conta Obrigatória
Os simulados de exames FCC, esquemas vetoriais, atlas de bandas, calculadora de dipolos/ROE e notificações diárias do BandKey rodam 100% localmente no seu dispositivo usando Room e Android DataStore. Nenhuma criação de conta ou conexão com a internet é necessária para estudar.

## 2. Login Opcional com Google e Sincronização no Cloud Firestore
Se você optar opcionalmente por entrar com o Google nas Configurações para sincronizar suas tentativas de exames, subelementos fracos, notas do tutor de IA e construções de antenas salvas entre dispositivos:
- A autenticação é gerenciada via Google Credential Manager e Firebase Authentication (`fleet-04-maani`, tenant `band-key-vwwzu`).
- Os registros sincronizados são armazenados estritamente sob o seu documento de usuário privado (`/users/{uid}/...`) no Cloud Firestore (`band-key`).
- Nós não vendemos, alugamos ou compartilhamos seus dados pessoais com anunciantes ou corretores de dados terceirizados.

## 3. Tutor de Conceitos de RF Gemini AI Opcional
Ao tocar em **Perguntar ao Tutor de RF Gemini**, apenas o texto público selecionado da questão FCC, o código do subelemento e o título do esquema são enviados ao Firebase AI Logic (`gemini-2.5-flash`) para gerar sua explicação de RF. Nenhuma informação de identificação pessoal está incluída nos prompts da IA.

## 4. Pagamentos e Google Play Billing
Assinaturas e desbloqueios vitalícios são processados diretamente pelo Google Play Billing. A Northfield Software LTD nunca recebe ou armazena os dados do seu cartão de crédito ou informações bancárias.

## 5. Permissões e Exclusão de Dados
O BandKey solicita zero permissões confidenciais em tempo de execução (sem câmera, localização, microfone ou contatos). As notificações (`POST_NOTIFICATIONS`) são estritamente opcionais para ações do quiz diário. Você pode sair da conta, exportar/excluir registros locais de estudo ou solicitar a exclusão de registros na nuvem a qualquer momento enviando um e-mail para `maanindersinghsidhu@gmail.com`.
