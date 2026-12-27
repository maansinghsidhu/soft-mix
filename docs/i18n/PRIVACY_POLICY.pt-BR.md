# Política de Privacidade — SoftMix

**Data de vigência:** 27 de dezembro de 2026  
**Desenvolvedor:** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**Contato de Suporte:** maanindersinghsidhu@gmail.com  
**URL da política online:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#soft-mix

## 1. Operação Local
O SoftMix (`com.northfield.softmix`) foi projetado para operar offline no seu dispositivo Android. Todos os presets de equipamentos, orçamentos, configurações de custos e históricos de cotação são armazenados localmente em um banco de dados Room SQLite e preferências DataStore.

## 2. Permissões
O SoftMix solicita **zero permissões sensíveis em tempo de execução** (sem câmera, localização, contatos ou armazenamento). Ao escolher analisar uma foto de mancha, o SoftMix utiliza o seletor de fotos do sistema Android, concedendo acesso temporário unicamente à imagem selecionada.

## 3. Sincronização em Nuvem e Recursos de IA (Pro)
- **Login com Google e Sincronização:** É estritamente opcional. Se ativado, os presets e orçamentos são armazenados em um banco de dados Cloud Firestore (`soft-mix`) seguro e vinculado ao seu ID de usuário (`uid`).
- **Firebase AI Logic:** Ao enviar uma foto da propriedade para inspeção online, a imagem é enviada com segurança para o Google Firebase AI Logic (`gemini-2.5-flash`) exclusivamente para retornar recomendações de segurança e SH %.
- **Google Play Billing:** Assinaturas e desbloqueios vitalícios são processados exclusivamente pelo Google Play Billing; a Northfield Software LTD nunca recebe ou armazena seus dados de pagamento.

## 4. Exclusão e Exportação de Dados
Você pode exportar seus dados como CSV ou JSON a qualquer momento, excluir registros locais ou solicitar a exclusão completa da conta enviando um e-mail para `maanindersinghsidhu@gmail.com`.
