-- Banco do FixForMe (MySQL 8).
-- O sistema roda este arquivo sozinho ao iniciar (Persistencia.criarTabelas). "IF NOT EXISTS" não apaga nada.
-- Os ids são gerados pelo sistema (Banco.proximoId), por isso só Certificado e MetricaDiaria usam AUTO_INCREMENT.

CREATE TABLE IF NOT EXISTS Plano (
    id    INT PRIMARY KEY,            -- 0 Gratuito, 1 Bronze, 2 Prata, 3 Ouro
    Nome  VARCHAR(20) NOT NULL,
    Valor FLOAT NOT NULL
);

CREATE TABLE IF NOT EXISTS Contratante (
    id                       INT PRIMARY KEY,
    Nome                     VARCHAR(100) NOT NULL,
    Senha                    VARCHAR(100) NOT NULL,
    Email                    VARCHAR(100) NOT NULL UNIQUE,
    Telefone                 VARCHAR(20),
    NotaContratante          FLOAT,   -- nota "histórica"; a nota exibida soma as avaliações reais (ReputacaoService)
    QtdAvaliacoesContratante INT,
    DataCriacao              DATE NOT NULL,
    Descricao                TEXT,    -- "sobre mim" do perfil de prestador
    ServicosContratados      INT,
    CorFoto                  VARCHAR(5)
);

CREATE TABLE IF NOT EXISTS Prestador (
    idContratante          INT PRIMARY KEY,
    CPF                    VARCHAR(11) NOT NULL UNIQUE,
    Cidade                 VARCHAR(100),   -- cidade onde atua
    Endereco               VARCHAR(200),
    Genero                 VARCHAR(20),
    Ativo                  BOOLEAN,
    NotaPrestador          FLOAT,
    QtdAvaliacoesPrestador INT,
    ServicosPrestados      INT,
    idPlano                INT,
    FOREIGN KEY (idContratante) REFERENCES Contratante (id),
    FOREIGN KEY (idPlano) REFERENCES Plano (id)
);

CREATE TABLE IF NOT EXISTS TipoServico (
    id   INT PRIMARY KEY,
    Nome VARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS PrestadorTipos (
    idTipoServico INT,
    idPrestador   INT,
    PRIMARY KEY (idTipoServico, idPrestador),
    FOREIGN KEY (idTipoServico) REFERENCES TipoServico (id),
    FOREIGN KEY (idPrestador) REFERENCES Prestador (idContratante)
);

CREATE TABLE IF NOT EXISTS Certificado (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    idPrestador INT NOT NULL,
    Descricao   VARCHAR(200),   -- nome do arquivo
    Imagem      INT,
    FOREIGN KEY (idPrestador) REFERENCES Prestador (idContratante)
);

CREATE TABLE IF NOT EXISTS MetricaDiaria (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    idPrestador   INT NOT NULL,
    Visualizacoes INT,   -- aparições nas buscas
    Acessos       INT,   -- acessos ao perfil
    Dia           DATE NOT NULL,
    UNIQUE (idPrestador, Dia),
    FOREIGN KEY (idPrestador) REFERENCES Prestador (idContratante)
);

CREATE TABLE IF NOT EXISTS Conversa (
    id            INT PRIMARY KEY,
    idContratante INT NOT NULL,
    idPrestador   INT NOT NULL,
    UNIQUE (idContratante, idPrestador),
    FOREIGN KEY (idContratante) REFERENCES Contratante (id),
    FOREIGN KEY (idPrestador) REFERENCES Prestador (idContratante)
);

CREATE TABLE IF NOT EXISTS Mensagem (
    id         INT PRIMARY KEY,
    idConversa INT NOT NULL,
    idAutor    INT,        -- NULL = aviso do sistema ("Pedido enviado em ...")
    Texto      TEXT,
    Horario    DATETIME,
    Lida       BOOLEAN,
    FOREIGN KEY (idConversa) REFERENCES Conversa (id),
    FOREIGN KEY (idAutor) REFERENCES Contratante (id)
);

CREATE TABLE IF NOT EXISTS Servico (
    id                   INT PRIMARY KEY,
    idContratante        INT NOT NULL,
    idPrestador          INT NOT NULL,
    Cidade               VARCHAR(100),
    Endereco             VARCHAR(200),
    Descricao            TEXT,
    Estado               VARCHAR(20) NOT NULL,   -- AGUARDANDO_ACEITE, EM_ANDAMENTO, FINALIZADO, CANCELADO, RECUSADO
    CriadoEm             DATETIME,
    AceitoEm             DATETIME,
    ConcluidoContratante BOOLEAN,
    ConcluidoPrestador   BOOLEAN,
    AvaliadoContratante  BOOLEAN,
    AvaliadoPrestador    BOOLEAN,
    MotivoCancelamento   VARCHAR(500),
    CanceladoPor         INT,
    FOREIGN KEY (idContratante) REFERENCES Contratante (id),
    FOREIGN KEY (idPrestador) REFERENCES Prestador (idContratante)
);

CREATE TABLE IF NOT EXISTS Avaliacao (
    id                INT PRIMARY KEY,
    idServico         INT,       -- NULL nas avaliações de exemplo sem serviço
    idAutor           INT NOT NULL,
    idAlvo            INT NOT NULL,
    AlvoComoPrestador BOOLEAN,   -- true: cliente avaliou o prestador; false: prestador avaliou o cliente
    Nota              INT NOT NULL,
    Comentario        TEXT,
    Data              DATETIME,
    FOREIGN KEY (idServico) REFERENCES Servico (id),
    FOREIGN KEY (idAutor) REFERENCES Contratante (id),
    FOREIGN KEY (idAlvo) REFERENCES Contratante (id)
);

CREATE TABLE IF NOT EXISTS Notificacao (
    id        INT PRIMARY KEY,
    idUsuario INT NOT NULL,
    Area      VARCHAR(20),   -- contratar ou prestacao
    Icone     VARCHAR(20),
    Quem      VARCHAR(100),
    Texto     VARCHAR(500),
    Link      VARCHAR(200),
    Instante  DATETIME,
    Lida      BOOLEAN,
    FOREIGN KEY (idUsuario) REFERENCES Contratante (id)
);

CREATE TABLE IF NOT EXISTS Denuncia (
    id       INT PRIMARY KEY,
    idAutor  INT NOT NULL,
    idAlvo   INT NOT NULL,
    Motivo   VARCHAR(50),
    Detalhes TEXT,
    CriadaEm DATETIME,
    FOREIGN KEY (idAutor) REFERENCES Contratante (id),
    FOREIGN KEY (idAlvo) REFERENCES Contratante (id)
);
