import { createBottomTabNavigator } from '@react-navigation/bottom-tabs';
import { createNativeStackNavigator } from '@react-navigation/native-stack';
import StaffWorkspaceScreen from '../screens/StaffWorkspaceScreen';
import InventoryScreen from '../screens/InventoryScreen';
import AddProductScreen from '../screens/AddProductScreen';
import ScanExitScreen from '../screens/ScanExitScreen';
import ExitResultScreen from '../screens/ExitResultScreen';

const Stack = createNativeStackNavigator();
const Tab = createBottomTabNavigator();

function StaffInventory(props) {
  return <InventoryScreen {...props} canAdd />;
}

function StaffTabs() {
  return (
    <Tab.Navigator>
      <Tab.Screen name="StaffHome" component={StaffWorkspaceScreen} options={{ title: 'Home' }} />
      <Tab.Screen name="Inventory" component={StaffInventory} />
      <Tab.Screen name="ScanExit" component={ScanExitScreen} options={{ title: 'Exit scan' }} />
    </Tab.Navigator>
  );
}

export default function StaffNavigator() {
  return (
    <Stack.Navigator>
      <Stack.Screen name="StaffTabs" component={StaffTabs} options={{ headerShown: false }} />
      <Stack.Screen name="AddProduct" component={AddProductScreen} options={{ title: 'Add inventory' }} />
      <Stack.Screen name="ExitResult" component={ExitResultScreen} options={{ title: 'Exit result' }} />
    </Stack.Navigator>
  );
}
