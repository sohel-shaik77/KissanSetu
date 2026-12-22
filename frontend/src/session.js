export const getUser = (role) => {
  try {
    return JSON.parse(localStorage.getItem(role) || sessionStorage.getItem(role));
  } catch {
    return null;
  }
};

export const logout = (role) => {
  localStorage.removeItem(role);
  sessionStorage.removeItem(role);
};
