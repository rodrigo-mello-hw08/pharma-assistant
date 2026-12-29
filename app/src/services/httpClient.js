export async function requestJson(url, options) {
  let response
  try {
    response = await fetch(url, options)
  } catch (error) {
    if (error.name === 'AbortError') throw error
    throw new Error('Não foi possível conectar ao serviço. Tente novamente.')
  }

  if (response.status === 204) return null

  let data
  try {
    data = await response.json()
  } catch (error) {
    if (error.name === 'AbortError') throw error
    throw new Error('O serviço está indisponível. Tente novamente.')
  }
  if (!response.ok) {
    const error = new Error(data?.mensagem || 'Não foi possível concluir a solicitação.')
    error.status = response.status
    throw error
  }
  return data
}
