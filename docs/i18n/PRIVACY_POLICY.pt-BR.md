# Política de Privacidade — QuillIndex

**Data de Vigência:** 28 de dezembro de 2026  
**Desenvolvedor:** Northfield Software LTD (Maani Singh), 89 Queens Head Road, Birmingham, Reino Unido  
**Contato:** `support@northfieldsoftware.co.uk` · `+447821354276`

## 1. Armazenamento Local Prioritário Offline
O QuillIndex opera offline por padrão. Digitalizações, configurações de filtros CLAHE, transcrições, linhas de censo e índices de sobrenomes são armazenados localmente no seu dispositivo dentro do banco de dados Room privado e preferências DataStore.

## 2. Recursos Opcionais em Nuvem (Nível Pro)
- **Paleografia Gemini 2.5 Flash (Firebase AI Logic):** Quando você toca explicitamente em **Transcrever Prancha** com o Pro ativo, a imagem aprimorada é transmitida com segurança para o Google Firebase AI Logic exclusivamente para retornar o JSON de transcrição estruturada.
- **Login Opcional com Google e Backup na Nuvem:** Entrar com o Google Credential Manager nas Configurações é estritamente opcional. Quando ativado, seus documentos e registros são armazenados no caminho privado do usuário (`users/{uid}/...`) no Cloud Firestore (`quill-index`).

## 3. Permissões e Zero Rastreadores de Terceiros
- **Câmera (`android.permission.CAMERA`):** Usada apenas ao capturar uma digitalização dentro da bancada de trabalho.
- **Seletor de Fotos:** Utiliza o seletor de fotos nativo sem permissões do Android.
- O QuillIndex contém **zero anúncios** e **zero SDKs de análise de comportamento de terceiros**.

## 4. Exclusão de Dados
Você pode sair da conta, limpar fólios locais ou solicitar a exclusão completa dos registros sincronizados na nuvem entrando em contato com `support@northfieldsoftware.co.uk`.
