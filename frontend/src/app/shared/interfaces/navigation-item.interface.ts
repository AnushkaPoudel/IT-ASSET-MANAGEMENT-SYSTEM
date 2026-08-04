export interface NavigationItem {

  label: string;

  icon: string;

  route: string;

  badge?: number;

  children?: NavigationItem[];

}