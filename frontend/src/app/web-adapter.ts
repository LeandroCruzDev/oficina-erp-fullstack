const API_BASE = '/api/v1';

async function apiRequest(path: string, options?: RequestInit) {
  const response = await fetch(`${API_BASE}${path}`, {
    headers: { 'Content-Type': 'application/json', ...(options?.headers || {}) },
    ...options,
  });
  if (!response.ok) {
    let detail = `Erro HTTP ${response.status}`;
    try {
      const err = await response.json();
      detail = err.detail || err.message || detail;
    } catch {}
    throw new Error(detail);
  }
  if (response.status === 204) return null;
  return response.json();
}

function mapClienteFromApi(c: any) {
  return { ...c, cpf: c.cpfCnpj || c.cpf || '' };
}

function mapVeiculoFromApi(v: any) {
  return { ...v, cliente_id: v.clienteId ?? v.cliente_id };
}

function getLocalList(key: string): any[] {
  try {
    return JSON.parse(localStorage.getItem(key) || '[]');
  } catch {
    return [];
  }
}

function saveLocalItem(key: string, item: any) {
  const list = getLocalList(key);
  if (item.id) {
    const idx = list.findIndex((x) => x.id === item.id);
    if (idx >= 0) list[idx] = { ...list[idx], ...item };
    else list.push(item);
  } else {
    item.id = Date.now();
    list.push(item);
  }
  localStorage.setItem(key, JSON.stringify(list));
  return item;
}

function deleteLocalItem(key: string, id: number) {
  const list = getLocalList(key).filter((x) => x.id !== id);
  localStorage.setItem(key, JSON.stringify(list));
}

if (!(window as any).electronAPI) {
  (window as any).electronAPI = {
    // --- CLIENTES (Spring Boot /api/v1/clientes) ---
    async listarClientes() {
      try {
        const data = await apiRequest('/clientes');
        const clientes = (data || []).map(mapClienteFromApi);
        return { success: true, clientes, data: clientes };
      } catch (e: any) {
        return { success: false, message: e.message, clientes: [] };
      }
    },

    async buscarClientePorNome(nome: string) {
      try {
        const data = await apiRequest('/clientes');
        const termo = (nome || '').toLowerCase().trim();
        const clientes = (data || [])
          .map(mapClienteFromApi)
          .filter((c: any) => !termo || c.nome?.toLowerCase().includes(termo));
        return { success: true, clientes, cliente: clientes[0] || null, data: clientes };
      } catch (e: any) {
        return { success: false, message: e.message, clientes: [] };
      }
    },

    async salvarCliente(form: any) {
      try {
        const payload = {
          nome: form.nome?.trim(),
          telefone: form.telefone?.trim() || '(00) 00000-0000',
          cpfCnpj: (form.cpfCnpj || form.cpf)?.trim() || null,
          email: form.email?.trim() || null,
        };
        const saved = form.id
          ? await apiRequest(`/clientes/${form.id}`, { method: 'PUT', body: JSON.stringify(payload) })
          : await apiRequest('/clientes', { method: 'POST', body: JSON.stringify(payload) });
        const cliente = mapClienteFromApi(saved);
        return { success: true, cliente, id: cliente.id };
      } catch (e: any) {
        return { success: false, message: e.message };
      }
    },

    // --- VEÍCULOS (Spring Boot /api/v1/veiculos) ---
    async listarVeiculos(clienteId?: number) {
      try {
        const data = await apiRequest('/veiculos');
        let veiculos = (data || []).map(mapVeiculoFromApi);
        if (clienteId) {
          veiculos = veiculos.filter((v: any) => Number(v.clienteId) === Number(clienteId));
        }
        return { success: true, veiculos, data: veiculos };
      } catch (e: any) {
        return { success: false, message: e.message, veiculos: [] };
      }
    },

    async buscarVeiculoPorPlaca(placa: string) {
      try {
        const data = await apiRequest('/veiculos');
        const busca = (placa || '').toUpperCase().trim();
        const veiculos = (data || []).map(mapVeiculoFromApi);
        const veiculo = veiculos.find((v: any) => v.placa?.toUpperCase() === busca) || null;
        return { success: !!veiculo, veiculo, veiculos: veiculo ? [veiculo] : [] };
      } catch (e: any) {
        return { success: false, message: e.message, veiculo: null };
      }
    },

    async salvarVeiculo(form: any) {
      try {
        const payload = {
          placa: form.placa?.toUpperCase().trim(),
          marca: form.marca?.trim() || 'Não informada',
          modelo: form.modelo?.trim() || 'Não informado',
          ano: form.ano ? Number(form.ano) : null,
          cor: form.cor?.trim() || null,
          combustivel: form.combustivel?.trim() || null,
          clienteId: Number(form.clienteId || form.cliente_id),
        };
        const saved = form.id
          ? await apiRequest(`/veiculos/${form.id}`, { method: 'PUT', body: JSON.stringify(payload) })
          : await apiRequest('/veiculos', { method: 'POST', body: JSON.stringify(payload) });
        const veiculo = mapVeiculoFromApi(saved);
        return { success: true, veiculo, id: veiculo.id };
      } catch (e: any) {
        return { success: false, message: e.message };
      }
    },

    // --- FALLBACK LOCAL (até criar endpoints no Spring Boot) ---
    async listarFuncionarios() {
      const funcionarios = getLocalList('erp_funcionarios');
      return { success: true, funcionarios, data: funcionarios };
    },
    async salvarFuncionario(form: any) {
      const funcionario = saveLocalItem('erp_funcionarios', { ...form });
      return { success: true, funcionario };
    },
    async excluirFuncionario(id: number) {
      deleteLocalItem('erp_funcionarios', id);
      return { success: true };
    },

    async listarOficinas() {
      const oficinas = getLocalList('erp_oficinas');
      return { success: true, oficinas, oficina: oficinas[0] || null, data: oficinas };
    },
    async salvarOficina(form: any) {
      const oficina = saveLocalItem('erp_oficinas', { ...form, id: form.id || 1 });
      return { success: true, oficina };
    },

    async listarProdutos() {
      const produtos = getLocalList('erp_produtos');
      return { success: true, produtos, data: produtos };
    },
    async salvarProduto(form: any) {
      const produto = saveLocalItem('erp_produtos', { ...form });
      return { success: true, produto };
    },
    async excluirProduto(id: number) {
      deleteLocalItem('erp_produtos', id);
      return { success: true };
    },

    async listarServicos() {
      const servicos = getLocalList('erp_servicos');
      return { success: true, servicos, data: servicos };
    },
    async salvarServico(form: any) {
      const servico = saveLocalItem('erp_servicos', { ...form });
      return { success: true, servico };
    },
    async excluirServico(id: number) {
      deleteLocalItem('erp_servicos', id);
      return { success: true };
    },

    async listarDocumentosCliente() {
      return { success: true, documentos: [] };
    },
    async abrirDocumento() {
      return { success: false, message: 'Disponível apenas no aplicativo Desktop.' };
    },
    async printPDF() {
      window.print();
      return { success: true };
    },
  };
}
