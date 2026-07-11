import { createRouter, createWebHistory } from 'vue-router'


const routes = [

  // ============================================
  // 根路径
  // ============================================
  {
    path: '/',
    redirect: '/login'
  },


  // ============================================
  // 后台管理登录
  // ============================================
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue'),
    meta: {
      requiresAuth: false
    }
  },


  // ============================================
  // 后台管理系统
  // ============================================
  {
    path: '/admin',
    component: () => import('../layouts/MainLayout.vue'),
    meta: {
      requiresAuth: true
    },

    children: [

      {
        path: '',
        name: 'AdminDashboard',
        component: () => import('../views/admin/Dashboard.vue'),
        meta: {
          title: '控制台'
        }
      },


      {
        path: 'users',
        name: 'AdminUsers',
        component: () => import('../views/admin/Users.vue'),
        meta: {
          title: '用户管理'
        }
      },


      {
        path: 'contract-control',
        name: 'AdminContractControl',
        component: () => import('../views/admin/ContractControl.vue'),
        meta: {
          title: '合约控制'
        }
      },


      {
        path: 'transactions',
        name: 'AdminTransactions',
        component: () => import('../views/admin/Transactions.vue'),
        meta: {
          title: '充值/提现/借款'
        }
      },


      {
        path: 'kyc',
        name: 'AdminKyc',
        component: () => import('../views/admin/AdminKyc.vue'),
        meta: {
          title: 'KYC管理'
        }
      },


      {
        path: 'settings',
        name: 'AdminSettings',
        component: () => import('../views/admin/Settings.vue'),
        meta: {
          title: '系统设置'
        }
      }

    ]
  },



  // ============================================
  // 用户端
  // ============================================
  {
    path: '/user',
    component: () => import('../layouts/UserLayout.vue'),

    meta:{
      requiresAuth:true
    },

    children:[


      {
        path:'',
        name:'UserHome',
        component:()=>import('../views/user/Home.vue'),
        meta:{
          title:'首页'
        }
      },


      {
        path:'login',
        name:'UserLogin',
        component:()=>import('../views/user/Login.vue'),
        meta:{
          requiresAuth:false
        }
      },


      {
        path:'register',
        name:'UserRegister',
        component:()=>import('../views/user/Register.vue'),
        meta:{
          requiresAuth:false
        }
      },


      {
        path:'market',
        name:'UserMarket',
        component:()=>import('../views/user/Market.vue'),
        meta:{
          title:'市场'
        }
      },


      {
        path:'contracts',
        name:'UserContracts',
        component:()=>import('../views/user/Contract.vue'),
        meta:{
          title:'合约'
        }
      },


      {
        path:'contract-history',
        name:'ContractHistory',
        component:()=>import('../views/user/ContractHistory.vue'),
        meta:{
          title:'合约历史'
        }
      },


      {
        path:'history',
        name:'UserHistory',
        component:()=>import('../views/user/History.vue'),
        meta:{
          title:'历史'
        }
      },


      {
        path:'assets',
        name:'UserAssets',
        component:()=>import('../views/user/Assets.vue'),
        meta:{
          title:'资产'
        }
      },


      {
        path:'withdraw',
        name:'UserWithdraw',
        component:()=>import('../views/user/Withdraw.vue'),
        meta:{
          title:'提现'
        }
      },


      {
        path:'loan',
        name:'UserLoan',
        component:()=>import('../views/user/Loan.vue'),
        meta:{
          title:'借款'
        }
      },


      {
        path:'kyc',
        name:'UserKyc',
        component:()=>import('../views/user/Kyc.vue'),
        meta:{
          title:'KYC认证'
        }
      },


      {
        path:'profile',
        name:'UserProfile',
        component:()=>import('../views/user/Profile.vue'),
        meta:{
          title:'个人信息'
        }
      }

    ]
  }


]




// ============================================
// 创建 Router
// ============================================

const router = createRouter({

  history:createWebHistory(),

  routes

})




// ============================================
// 路由守卫
// ============================================

router.beforeEach((to)=>{


  const token = localStorage.getItem('token')


  const requiresAuth = to.meta.requiresAuth !== false



  // 未登录访问需要权限页面
  if(requiresAuth && !token){

    return '/login'

  }



  // 已登录访问登录页面
  if(
      (to.path === '/login' || to.path === '/user/login')
      &&
      token
  ){


    if(to.path === '/login'){

      return '/admin'

    }


    return '/user'


  }



  return true


})



export default router