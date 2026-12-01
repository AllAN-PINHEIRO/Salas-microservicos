export interface LoginRequest {
  email: string;
  senha: string;
}

export interface LoginResponse {
  tipo: string;
  token: string;
  usuarioId: string;
}

export interface CadastroRequest {
  nomeCompleto: string;
  whatsapp: string;
  email: string;
  senha: string;
}

// Autenticacao local (sessao no proprio navegador) para esta versao sem servico de auth.
// A proposta preve a autenticacao no gateway como um servico dedicado numa etapa futura.
// Enquanto isso, o login apenas cria uma sessao local para liberar as telas do sistema.

function novoUsuarioId(): string {
  if (typeof crypto !== 'undefined' && 'randomUUID' in crypto) {
    return crypto.randomUUID();
  }
  return 'local-' + Date.now().toString(16);
}

export const authService = {
  login: async (data: LoginRequest): Promise<LoginResponse> => {
    if (!data.email || !data.senha) {
      throw { response: { data: { message: 'Informe email e senha' } } };
    }
    return {
      tipo: 'Bearer',
      token: 'local-' + novoUsuarioId(),
      usuarioId: novoUsuarioId(),
    };
  },

  cadastro: async (_data: CadastroRequest): Promise<void> => {
    // Sem servico de auth nesta versao: o cadastro apenas conclui e o usuario pode entrar.
    return;
  },

  logout: () => {
    localStorage.removeItem('token');
    localStorage.removeItem('usuarioId');
  },
};
