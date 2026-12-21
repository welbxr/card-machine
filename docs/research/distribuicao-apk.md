# Distribuição do APK fora da Play Store

Pesquisa da [issue #5](https://github.com/welbxr/android-card-machine-board/issues/5). Consultas feitas em 21/12/2026. O que não está marcado como **inferência** está na fonte citada.

## Resposta curta

- **Hoje, no Brasil, um APK baixado do GitHub ainda se instala como sempre**: a pessoa autoriza o navegador a instalar apps e confirma. A verificação de desenvolvedor já vale no país desde 30/09/2026, mas só para apps vindos de sete lojas.
- **Isso tem prazo.** A expansão mundial, para todas as fontes de instalação, começa em janeiro de 2027 e leva "vários meses". Não há data publicada para o sideload no Brasil.
- **Depois disso**, um app sem registro só instala, e só atualiza, por adb ou com o "fluxo avançado" ativado no celular (espera única de 24 horas).
- **Recomendação**: publicar em GitHub Releases sem registro, com chave de assinatura própria e permanente. Pagar os US$ 25 do registro completo só se o atrito passar a incomodar. A conta gratuita não serve para download público.

## 1. Verificação de desenvolvedor

### Calendário

| Data | O que muda | Fonte |
|---|---|---|
| Agosto de 2026 | Lançamento das contas de distribuição limitada e do fluxo avançado | [Página do programa](https://developer.android.com/developer-verification) |
| 30/09/2026 | Passa a valer no Brasil, Indonésia, Singapura e Tailândia, só para Google Play, HONOR, OPPO, Galaxy Store, Palm Store, V-Appstore e GetApps | [Guia, atualizado em 30/11/2026](https://developer.android.com/developer-verification/guides) |
| Janeiro de 2027 | Começa a expansão mundial com as mesmas sete distribuidoras; depois, aos poucos, todos os países e "todas as fontes de instalação", ao longo de vários meses | [Blog do Android, 19/11/2026](https://developer.android.com/blog/posts/android-developer-verification-2027) |

O [FAQ oficial](https://developer.android.com/developer-verification/guides/faq) (resposta de 15/07/2026) diz que, para quem instala o APK diretamente, os requisitos "won't apply to your app yet". A regra alcança aparelhos certificados com Android 8 ou superior (resposta de 10/11/2026), o que **por inferência** inclui o POCO X4 GT com a ROM de fábrica.

Duas ressalvas sobre o Brasil:

- **Fontes do Google divergem.** A [ajuda do Android Developer Console](https://support.google.com/android-developer-console/answer/16561738?hl=en) fala em "quatro países", mas lista só três, sem o Brasil. O post de 19/11/2026 e o guia de 30/11/2026 incluem o Brasil, e sigo esses dois.
- **Há contestação no Cade.** Segundo [notícia de 29/09/2026](https://bricscompetition.org/news/brazils-cade-probes-googles-new-android-developer-verification-rules) (fonte secundária), o órgão recebeu ao menos seis reclamações, duas com pedido de medida preventiva. Não encontrei decisão.

### Caminhos disponíveis

| | Sem registro | Conta limitada | Conta completa |
|---|---|---|---|
| Custo | Zero | Zero | US$ 25, uma vez |
| Documento oficial | Não | Não, mas pede conta Google com verificação em duas etapas e perfil de pagamentos com nome e endereço | Sim, mais comprovante de endereço |
| Quem instala | Qualquer pessoa | Até 50 aparelhos autorizados um a um | Qualquer pessoa |
| Experiência após a expansão | Fluxo avançado ou adb | Convite por QR code ou link, com código de autorização | Igual à de hoje |

Fontes: [guia](https://developer.android.com/developer-verification/guides), [distribuição limitada, atualizada em 01/12/2026](https://developer.android.com/developer-verification/guides/limited-distribution), [distribuição completa](https://developer.android.com/developer-verification/guides/full-distribution), [escolha da distribuição](https://support.google.com/android-developer-console/answer/16640817?hl=en). Textos mais antigos citam 20 aparelhos; o limite subiu para 50.

**A conta limitada atrapalha a publicação aberta.** A [ajuda oficial](https://support.google.com/android-developer-console/answer/17131204?hl=en) diz que aparelhos não autorizados não conseguem instalar nem atualizar apps com os nomes de pacote registrados nela. Ela também só aceita nomes "never been seen before on Android". **Inferência**: registrar ali o mesmo `applicationId` do APK público pode bloquear desconhecidos que hoje conseguiriam instalar.

### Fluxo avançado

Passos do usuário, segundo a [ajuda do Android](https://support.google.com/android/answer/17588095?hl=en) e o [FAQ](https://developer.android.com/developer-verification/guides/faq):

1. Ativar as opções do desenvolvedor.
2. Em Sistema > Opções do desenvolvedor, ligar "Allow apps from unverified developers" (nome em inglês; o menu pode variar por fabricante).
3. Confirmar que ninguém está orientando a mudança, reiniciar e se autenticar.
4. Esperar 24 horas, uma única vez, e confirmar com biometria ou PIN.
5. Escolher 7 dias ou prazo indefinido. A cada instalação ainda aparece um aviso, com "Install anyway".

As opções do desenvolvedor podem ser desligadas depois. Com o fluxo desativado, **atualizações de apps sem registro falham** (FAQ, 25/03/2026).

### adb

Instalar por adb não exige verificação nem a espera de 24 horas (FAQ, 03/09/2025 e 23/03/2026). `adb install -r arquivo.apk` [reinstala mantendo os dados](https://developer.android.com/tools/adb).

## 2. O que a pessoa encontra ao instalar hoje

- No Android 8 ou superior, é preciso liberar "Instalar apps desconhecidos" para o navegador ou gerenciador de arquivos usado ([documentação](https://developer.android.com/studio/publish#unknown-sources)).
- O Play Protect pode mostrar "hasn't seen this app before" e sugerir uma análise. O bloqueio automático mira apps que pedem SMS, leitura de notificações ou acessibilidade; um `targetSdk` mais de duas versões atrás também gera aviso ([orientação, atualizada em 14/12/2026](https://developers.google.com/android/play-protect/warning-dev-guidance)). **Inferência**: um app offline que só usa NFC não cai no bloqueio.

## 3. Assinatura e guarda da chave

Fatos da [documentação de assinatura](https://developer.android.com/studio/publish/app-signing), atualizada em 15/12/2026:

- Todo APK precisa ser assinado, e uma atualização só é aceita se o certificado for o mesmo.
- Fora do Play App Signing, perder a chave significa não poder mais atualizar o app. Quem a obtiver pode assinar versões maliciosas em nome do autor.
- A validade recomendada é de 25 anos ou mais.
- Em código aberto, as senhas devem sair dos arquivos Gradle e ficar num `keystore.properties` separado.
- O certificado vai dentro do APK com as informações digitadas ao criar a chave. **Inferência**: use um pseudônimo ou o nome do projeto, não dados pessoais.

A [rotação de chave](https://source.android.com/docs/security/features/apksigning/v3) existe desde o Android 9, mas precisa da chave antiga para assinar a troca. Não resolve perda.

Ao abrir o repositório, [o código e o histórico e os logs do Actions ficam visíveis a todos](https://docs.github.com/en/repositories/managing-your-repositorys-settings-and-features/managing-repository-settings/setting-repository-visibility). Por isso a chave nunca deve entrar em um commit, nem enquanto ele for privado.

| Onde assinar | A favor | Contra |
|---|---|---|
| No computador do dono | A chave não sai dali; nada a configurar | Publicação manual; exige backup |
| No GitHub Actions | Publicação automática e rastreável | A chave (em Base64) vira secret |

Se um dia for para o Actions: secrets [não são passados a workflows disparados por forks](https://docs.github.com/en/actions/security-for-github-actions/security-guides/using-secrets-in-github-actions), e um environment com [revisor obrigatório](https://docs.github.com/en/actions/reference/workflows-and-actions/deployments-and-environments) segura o acesso até a aprovação (no plano gratuito, só em repositório público).

## 4. GitHub Releases

- Cada arquivo pode ter até 2 GiB, sem limite de banda ([limites](https://docs.github.com/en/repositories/releasing-projects-on-github/about-releases)).
- `/releases/latest/download/NOME.apk` aponta sempre para a última versão, se o nome do arquivo não mudar ([links](https://docs.github.com/en/repositories/releasing-projects-on-github/linking-to-releases)).
- O GitHub calcula e mostra o SHA-256 de cada arquivo ([changelog, 03/06/2025](https://github.blog/changelog/2025-06-03-releases-now-expose-digests-for-release-assets/)).
- [Releases imutáveis](https://docs.github.com/en/code-security/concepts/supply-chain-security/immutable-releases) impedem trocar o APK ou mover a tag depois de publicar. Crie como rascunho, anexe o APK e só então publique.

## 5. Atualizar sem perder a Partida

A atualização por cima preserva os dados do app se estas condições forem cumpridas:

1. **Mesmo `applicationId`.** Se mudar, o Android trata como [outro app](https://developer.android.com/build/configure-app-module).
2. **Mesma chave.** Com outra, a atualização é recusada. A saída seria desinstalar, o que [apaga os dados do app](https://developer.android.com/training/data-storage/app-specific).
3. **`versionCode` maior a cada versão.** O Android [impede instalar um menor](https://developer.android.com/studio/publish/versioning) sobre a versão atual.
4. **Migração do banco, se for usado Room.** Toda mudança de esquema precisa de migração testada. `fallbackToDestructiveMigration` [apaga todos os dados](https://developer.android.com/training/data-storage/room/migrating-db-versions) quando falta um caminho.

O [Auto Backup](https://developer.android.com/identity/data/autobackup) vem ligado por padrão e pode restaurar dados ao reinstalar, mas depende de o usuário ter backup ativo, Wi-Fi e 24 horas desde o último. Serve de rede extra, não de garantia.

**Inferência importante para o celular de testes**: a versão de desenvolvimento usa a chave de debug, então a versão publicada não instala por cima dela. Usar [`applicationIdSuffix = ".debug"`](https://developer.android.com/build/build-variants) deixa as duas conviverem.

## 6. Recomendação

Para um projeto pessoal, gratuito e publicado em GitHub Releases:

1. **Antes do primeiro APK público**, fixar o `applicationId` definitivo e gerar uma chave de release com validade de 25 anos ou mais. Guardar o keystore e as senhas em dois lugares fora do repositório.
2. **Assinar localmente** e publicar com release imutável. Informar no README a impressão digital do certificado, obtida com [`apksigner verify --print-certs`](https://developer.android.com/tools/apksigner).
3. **Não registrar o app por enquanto.** Explicar no README a instalação atual, o fluxo avançado e o adb.
4. **Não usar a conta limitada com o `applicationId` público.** Ela só faz sentido se o app ficar restrito a até 50 aparelhos de conhecidos.
5. **Rever quando o Google anunciar a data do sideload no Brasil.** Se as 24 horas de espera afastarem as pessoas, a conta completa (US$ 25 e documento) remove o atrito. Dá para [registrar um app já publicado](https://developer.android.com/developer-verification/guides/android-developer-console) provando a posse da chave. **Inferência**: mantendo pacote e chave, quem já instalou não perde a Partida.

## 7. O que ficou incerto

- A data em que o sideload no Brasil passa a exigir registro, e o desfecho no Cade.
- Se o fluxo avançado ou o adb contornam o bloqueio de um pacote registrado em conta limitada num aparelho não autorizado.
- Se dá para passar da conta limitada para a completa sem recomeçar: o FAQ (08/06/2026) promete a migração, e a ajuda do Console manda criar outra conta e transferir os pacotes.
- Como o fluxo avançado aparece no HyperOS/MIUI do POCO. Nada aqui foi testado em aparelho.
