# SoftMix — Aplicativo de Proporção e Orçamentos de Lavagem sob Pressão

**SoftMix** (`com.northfield.softmix`) é um instrumento de campo de alto contraste e legível sob a luz do sol, construído especificamente para empreiteiros de lavagem sob pressão e soft-wash. Dose concentrações exatas de Hipoclorito de Sódio (SH %) e crie orçamentos para calçadas, telhados e revestimentos em segundos e offline.

## Principais Capacidades
- **Seletor Proportioner de Anel Duplo (`0–5`):** Seletor interativo em Compose com detentores hápticos simulando válvulas de SH, água e surfactante, receitas de tanques e taxas de injeção downstream (`10:1`, `15:1`, `20:1`).
- **Presets de Segurança de Superfície:** Faixas de SH e uso de galões para revestimento de vinil, estuco/EIFS, telhados de telhas asfálticas, concreto, decks de madeira e alvenaria.
- **Pilha de Orçamentos de Superfície:** Estimador de pés quadrados e lineares com multiplicadores de inclinação (`1.00x`–`1.55x`), telemetria de margem bruta, pacotes Bom/Melhor/Ótimo e compartilhamento SMS / CSV / PDF Pro.
- **Widget Jetpack Glance:** Fixe seu preset de equipamento ativo diretamente na tela inicial do seu tablet ou telefone.
- **Consultor de IA para Manchas e Substratos (Pro):** Usa o seletor de fotos do Android + Firebase AI Logic (`gemini-2.5-flash`) com pré-via heurística para classificar manchas e proteger superfícies delicadas.
- **Sincronização em nuvem opcional (Pro):** Autenticação Google Credential Manager + Firebase Auth e Cloud Firestore (`soft-mix`).

## Funcionamento Offline e Privacidade
- Os calculadores principais, o banco de dados Room e as exportações funcionam 100% offline, sem logins obrigatórios e sem anúncios.
- Zero permissões de tempo de execução (seletor de fotos apenas ao selecionar voluntariamente uma imagem da propriedade).
- Consulte [PRIVACY_POLICY.pt-BR.md](PRIVACY_POLICY.pt-BR.md) para mais detalhes.
