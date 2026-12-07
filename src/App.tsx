
import {
  createBrowserRouter,
  Navigate,
  Outlet,
  RouterProvider,
} from 'react-router-dom'

import { AuthProvider, homeFor, useAuth } from './auth/AuthContext'
import Shell from './components/Shell'
import type { Role } from './types'

import { Login, Register } from './pages/AuthPages'

// import Restaurants from './pages/customer/Restaurants'
// import RestaurantMenu from './pages/customer/RestaurantMenu'
// import CartPage from './pages/customer/CartPage'
// import MyOrders from './pages/customer/MyOrders'
// import OrderTracking from './pages/customer/OrderTracking'

// import RestaurantOrders from './pages/restaurant/RestaurantOrders'
// import MenuManager from './pages/restaurant/MenuManager'

// import Deliveries from './pages/delivery/Deliveries'

// import AdminUsers from './pages/admin/AdminUsers'
// import AdminOverview from './pages/admin/AdminOverview'
// import AdminRestaurants from './pages/admin/AdminRestaurants'

// import Notifications from './pages/Notifications'

function Guard({ role }: { role: Role }) {
  const { user } = useAuth()

  if (!user) return <Navigate to="/login" replace />

  if (user.role !== role) {
    return <Navigate to={homeFor(user.role)} replace />
  }

  return (
    <Shell>
      <Outlet />
    </Shell>
  )
}

function AnyRole() {
  const { user } = useAuth()

  if (!user) return <Navigate to="/login" replace />

  return (
    <Shell>
      <Outlet />
    </Shell>
  )
}

const router = createBrowserRouter([
  {
    path: '/login',
    element: <Login />,
  },
  {
    path: '/register',
    element: <Register />,
  },

  // Customer portal
  // {
  //   element: <Guard role="CUSTOMER" />,
  //   children: [
  //     { path: '/', element: <Restaurants /> },
  //     { path: '/restaurants/:id', element: <RestaurantMenu /> },
  //     { path: '/cart', element: <CartPage /> },
  //     { path: '/orders', element: <MyOrders /> },
  //     { path: '/orders/:id', element: <OrderTracking /> },
  //   ],
  // },

  // Restaurant owner portal
  // {
  //   path: '/restaurant',
  //   element: <Guard role="RESTAURANT_OWNER" />,
  //   children: [
  //     { index: true, element: <RestaurantOrders /> },
  //     { path: 'menu', element: <MenuManager /> },
  //   ],
  // },

  // Delivery partner portal
  // {
  //   path: '/delivery',
  //   element: <Guard role="DELIVERY_PARTNER" />,
  //   children: [
  //     { index: true, element: <Deliveries /> },
  //   ],
  // },

  // Admin portal
  // {
  //   path: '/admin',
  //   element: <Guard role="ADMIN" />,
  //   children: [
  //     { index: true, element: <AdminOverview /> },
  //     { path: 'users', element: <AdminUsers /> },
  //     { path: 'restaurants', element: <AdminRestaurants /> },
  //   ],
  // },

  // Notifications for signed-in users
  // {
  //   element: <AnyRole />,
  //   children: [
  //     { path: '/notifications', element: <Notifications /> },
  //   ],
  // },

  // Catch-all redirect
  {
    path: '*',
    element: <Navigate to="/login" replace />,
  },
])

function App() {
  return (
    <AuthProvider>
      <RouterProvider router={router} />
    </AuthProvider>
  )
}

export default App
