# URBS — Projeto completo

**Aplicação acadêmica para registrar e acompanhar problemas de infraestrutura urbana em Montes Claros–MG.** O URBS reúne um mapa de ocorrências, formulário com seleção de localização e acompanhamento do status em uma interface integrada à API PHP e ao banco MySQL.

**[Ver o percurso em GIF](https://github.com/sauloz20/urbs#readme)** · [Abrir o protótipo estático](https://raw.githack.com/sauloz20/urbs/main/public/index.html)

O GIF e o protótipo mostram a experiência de navegação. Para testar cadastro, sessão e gravação no banco, siga a instalação abaixo.

> O URBS é um projeto acadêmico independente e não possui vínculo com a Prefeitura de Montes Claros. Os pontos exibidos como exemplo são fictícios; os registros cadastrados são armazenados apenas no banco configurado para esta aplicação.

## Tecnologias

- Frontend: HTML, CSS e JavaScript, Leaflet, GSAP e CesiumJS.
- Backend: PHP 8+, PDO e sessões.
- Banco de dados: MySQL ou MariaDB.
- Mapa: Leaflet com OpenStreetMap.

## Trabalho em dupla

- Frontend e integração: [Saulo Gabriel Rodrigues Guimarães](https://github.com/sauloz20).
- Backend: [Davi161108](https://github.com/Davi161108).
- Repositórios de origem: [interface URBS](https://github.com/sauloz20/urbs) · [backend do projeto](https://github.com/Davi161108/TCC-Project).

## Executar com XAMPP

1. Clone o repositório dentro de `htdocs` do XAMPP. O projeto fica em `htdocs/urbs-pjcompleto/urbs/` com o nome padrão do clone.
2. Abra o XAMPP e inicie **Apache** e **MySQL**.
3. Acesse o phpMyAdmin em `http://localhost/phpmyadmin` e importe [`urbs/database/urbs.sql`](database/urbs.sql), a partir da raiz do clone.
4. Confira a conexão em [`urbs/backend/config/database.php`](backend/config/database.php). O arquivo lê `DB_HOST`, `DB_NAME`, `DB_USER` e `DB_PASS` do ambiente do PHP. Os valores padrão atendem à instalação local padrão do XAMPP.
5. Abra `http://localhost/urbs-pjcompleto/urbs/public/`. Se você escolheu outro nome para a pasta do clone, troque apenas o primeiro segmento do caminho.

Use o endereço pelo Apache do XAMPP, não abra os arquivos diretamente e não use apenas Live Server: a autenticação e os registros dependem do PHP e do MySQL.

## Fluxo da aplicação

- Crie uma conta pela tela **Entrar**. O cadastro exige senha com pelo menos 8 caracteres.
- Entre com a conta para visualizar o mapa e registrar ocorrências.
- O formulário permite selecionar a categoria, descrever o problema e marcar a localização no mapa.
- A pessoa que registrou pode editar ou excluir a própria ocorrência enquanto ela estiver com status **Novo**.
- Contas com papel `resolver` ou `master` podem atualizar o status, conforme as permissões da API.

Para promover uma conta localmente a administradora, altere seu papel diretamente no phpMyAdmin, depois de criar a conta:

```sql
UPDATE users SET role = 'master' WHERE email = 'seu-email@exemplo.com';
```

Não existe conta administrativa pré-cadastrada. Não use essa alteração em um servidor aberto ao público.

## Estrutura

```text
public/                   Interface URBS principal
backend/config/            Conexão com MySQL
backend/public/api/        Endpoints de autenticação e ocorrências
backend/src/               Middleware e regras do backend
database/                  Esquema inicial e migração
```

A estrutura acima é relativa à pasta `urbs/`. A interface principal está em `public/`.

## Verificar a instalação

1. Crie uma conta fictícia e entre pelo mesmo endereço do Apache.
2. Abra o mapa e registre uma ocorrência fictícia com categoria, título, descrição e ponto no mapa.
3. Confirme o retorno ao mapa, reabra a ocorrência e verifique se ela permanece disponível após recarregar a página.
4. Edite a ocorrência enquanto o status estiver como **Novo** e confira se a alteração persiste.

## Observações

- A migração `database/migrations/001_integracao_frontend.sql` serve para quem já tem o esquema antigo do backend. Em uma instalação nova, importe somente `database/urbs.sql`.
- O login depende de cookies de sessão e funciona sob o mesmo host no XAMPP.
- A experiência 3D usa imagens e bibliotecas servidas por provedores externos; o restante do aplicativo requer PHP e MySQL locais.
- Este projeto é demonstrativo. Não publique dados pessoais ou reais sem revisar hospedagem, privacidade e segurança.
- Em uma hospedagem, use um usuário de banco dedicado e configure as credenciais no ambiente do PHP.
