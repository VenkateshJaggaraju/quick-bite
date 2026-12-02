import { Navigate, Outlet, Route, Routes } from 'react-router-dom'
import { homeFor, useAuth } from './auth/AuthContext'
import Shell from './components/Shell'
import type { Role } from './types'
import { Login, Register } from './pages/AuthPages'
import Restaurants from './pages/customer/Restaurants'
import RestaurantMenu from './pages/customer/RestaurantMenu'
import CartPage from './pages/customer/CartPage'
import MyOrders from './pages/customer/MyOrders'
import OrderTracking from './pages/customer/OrderTracking'
import RestaurantOrders from './pages/restaurant/RestaurantOrders'
import MenuManager from './pages/restaurant/MenuManager'
import Deliveries from './pages/delivery/Deliveries'
import AdminUsers from './pages/admin/AdminUsers'
import AdminOverview from './pages/admin/AdminOverview'
import AdminRestaurants from './pages/admin/AdminRestaurants'
import Notifications from './pages/Notifications'

function Guard({ role }: { role: Role }) {
  const { user } = useAuth()
  if (!user) return <Navigate to="/login" replace />
  if (user.role !== role) return <Navigate to={homeFor(user.role)} replace />
  return <Shell><Outlet /></Shell>
}

function AnyRole() {
  const { user } = useAuth()
  if (!user) return <Navigate to="/login" replace />
  return <Shell><Outlet /></Shell>
}

export default function App() {
  return (
    <Routes>
      <Route path="/login" element={<Login />} />
      <Route path="/register" element={<Register />} />

      {/* Customer portal */}
      <Route element={<Guard role="CUSTOMER" />}>
        <Route path="/" element={<Restaurants />} />
        <Route path="/restaurants/:id" element={<RestaurantMenu />} />
        <Route path="/cart" element={<CartPage />} />
        <Route path="/orders" element={<MyOrders />} />
        <Route path="/orders/:id" element={<OrderTracking />} />
      </Route>

      {/* Restaurant portal */}
      <Route element={<Guard role="RESTAURANT_OWNER" />}>
        <Route path="/restaurant" element={<RestaurantOrders />} />
        <Route path="/restaurant/menu" element={<MenuManager />} />
      </Route>

      {/* Delivery partner portal */}
      <Route element={<Guard role="DELIVERY_PARTNER" />}>
        <Route path="/delivery" element={<Deliveries />} />
      </Route>

      {/* Admin portal */}
      <Route element={<Guard role="ADMIN" />}>
        <Route path="/admin" element={<AdminOverview />} />
        <Route path="/admin/users" element={<AdminUsers />} />
        <Route path="/admin/restaurants" element={<AdminRestaurants />} />
      </Route>

      {/* Any signed-in role */}
      <Route element={<AnyRole />}>
        <Route path="/notifications" element={<Notifications />} />
      </Route>

      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  )
}
