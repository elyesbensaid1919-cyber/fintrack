export interface Notification {
  id:          string;
  userId:      string;
  category:    string;
  period:      string;
  limitAmount: number;
  spentAmount: number;
  message:     string;
  read:        boolean;
  createdAt:   string;
}
