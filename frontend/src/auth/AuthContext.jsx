import { createContext, useContext, useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { authApi, authStorage, setUnauthorizedHandler } from '../api.js'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
    // Start with whoever is saved in localStorage (if the token hasn't expired)
    const [user, setUser] = useState(() => authStorage.getUser())
    const navigate = useNavigate()

    // If any request gets 401 (expired/invalid token): log out and go to login
    useEffect(() => {
        setUnauthorizedHandler(() => {
            setUser(null)
            navigate('/login', { replace: true, state: { expired: true } })
        })
    }, [navigate])

    const login = async (email, password) => {
        const auth = await authApi.login(email, password)
        setUser(authStorage.save(auth))
    }

    const register = async (name, email, password) => {
        const auth = await authApi.register(name, email, password)
        setUser(authStorage.save(auth))
    }

    const logout = () => {
        authStorage.clear()
        setUser(null)
        navigate('/login', { replace: true })
    }

    const value = {
        user,
        isAdmin: user?.role === 'ADMIN',
        login,
        register,
        logout,
    }

    return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

// Any page can call useAuth() to get the user, login, logout...
export function useAuth() {
    return useContext(AuthContext)
}