declare namespace Api {
  namespace Auth {
    interface LoginToken {
      token: string;
      userId: number;
      username: string;
      nickname: string;
      avatar: string | null;
      role: number;
    }

    interface UserInfo {
      userId: string;
      userName: string;
      roles: string[];
      buttons: string[];
    }
  }
}
