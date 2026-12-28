# QuillIndex — Bancada de Trabalho de Paleografia Cursiva e Registros de Censo

**QuillIndex** (`com.northfield.quillindex`) é um estúdio de genealogia e manuscritos arquivísticos desenvolvido para **aprimoramento de tinta 100% offline**, **transcrição cursiva ancorada por linhas** e **indexação estruturada de colunas de censo**.

## Principais Recursos
- **Mecanismo CLAHE no dispositivo para remoção de manchas e transparência**: Separa traços de tinta ferro-gálica e grafite de manchas amareladas e vazamentos do verso com uma tela dividida interativa.
- **Bancada de trabalho com rolagem dividida sincronizada**: Toque em qualquer âncora de linha na prancha para focar e editar a linha correspondente, ou divida linhas diretamente em colunas tabulares.
- **Seletor de fotos sem permissões e compartilhamento**: Importe digitalizações via seletor do sistema ou compartilhe imagens diretamente no QuillIndex, exportando Markdown, texto simples ou CSV seguro.
- **QuillIndex Pro**: Paleografia multimodal **Gemini 2.5 Flash**, **dossiês em PDF** lado a lado, **pacotes de pesquisa ZIP**, indexação de sobrenomes entre documentos e **backup opcional no Cloud Firestore**.

## Compilação e Verificação
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
./gradlew assembleRelease
```

## Privacidade e Suporte
- Política de Privacidade: [PRIVACY_POLICY.pt-BR.md](PRIVACY_POLICY.pt-BR.md)
- Desenvolvedor: Northfield Software LTD (`support@northfieldsoftware.co.uk`)
