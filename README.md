# Sit.io

Projeto CRUD de POO com Java Swing, Maven e MySQL. O menu **Gerenciar** abre os cadastros de proprietários, espécies, tipos de procedimento, sítios, animais e procedimentos.

## Executar

1. Use o JDK 21 ou superior e um servidor MySQL.
2. Execute o script [db_sitio.sql](db_sitio.sql) no MySQL. Ele cria o banco e as tabelas que ainda não existem.
3. Copie [mysql.example.properties](mysql.example.properties) para `mysql.local.properties` na pasta do projeto e preencha o usuário e a senha do MySQL. O Git ignora esse arquivo local.
4. Abra a pasta do projeto no NetBeans e execute o projeto. A classe principal é `views.TelaPrincipal`.

## Cadastros relacionados

1. Cadastre um proprietário e selecione-o no cadastro de sítios.
2. Cadastre uma espécie e selecione o sítio e a espécie no cadastro de animais.
3. Cadastre um tipo de procedimento. Em **Gerenciar → Procedimentos**, informe as datas no formato `dd/mm/aaaa` e selecione um ou mais animais com Ctrl + clique. Use **Histórico por animal** para filtrar os procedimentos registrados.

As telas que têm arquivos `.form` podem ser abertas no editor visual do NetBeans. As telas de sítios, animais e procedimentos são montadas em Java Swing.

- `model.bean` contém as entidades.
- `model.dao` contém as operações de cadastro, consulta, edição e exclusão.
- `views` contém as telas Swing.
- `conexao` contém a configuração JDBC.
