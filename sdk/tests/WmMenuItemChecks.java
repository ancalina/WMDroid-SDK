package me.ancal.wmdroid.sdk;

/** Immutable menu data; attached popup behavior is checked separately. */
public final class WmMenuItemChecks {
    private static int passed;
    private interface Attempt {void run();}
    public static void main(String[] args){
        WmMenuItem command=WmMenuItem.command(42,"Run"),checked=WmMenuItem.checked(43,"Check",true),separator=WmMenuItem.separator();
        WmMenuItem[] children={command,checked};
        WmMenuItem submenu=WmMenuItem.submenu("Branch",children);
        for(WmMenuItem item:new WmMenuItem[]{command,checked,separator,submenu}){
            check(!item.defaultCommand,"factory default false");
            WmMenuItem marked=item.withDefault(true);
            check(marked!=item&&marked.defaultCommand&&!item.defaultCommand,"default mark immutable");
            sameData(item,marked);
            WmMenuItem disabled=marked.withEnabled(false);
            check(!disabled.enabled&&disabled.defaultCommand&&marked.enabled==item.enabled,"disable preserves default and source");
            check(disabled.checked==item.checked&&disabled.separator==item.separator,"disable preserves other flags");
            WmMenuItem cleared=disabled.withDefault(false);
            check(!cleared.defaultCommand&&!cleared.enabled&&disabled.defaultCommand,"clear default preserves disabled source");
            sameData(disabled,cleared);
            check(cleared.withEnabled(true).withDefault(true).defaultCommand,"enable/default chain");
        }
        children[0]=separator;
        check(submenu.children()[0]==command,"constructor copies children");
        WmMenuItem marked=submenu.withDefault(true).withEnabled(false);
        WmMenuItem[] copy=marked.children();copy[0]=separator;
        check(marked.children()[0]==command&&submenu.children()[0]==command,"both immutable copies protect child array");
        check(command.id==42&&command.enabled&&!command.checked&&!command.separator&&!command.hasChildren(),"command data");
        check(checked.checked&&checked.id==43&&!checked.hasChildren(),"check data independent of default");
        check(separator.id==0&&separator.label.isEmpty()&&separator.separator&&!separator.enabled&&!separator.hasChildren(),"separator data");
        check(submenu.id==0&&submenu.hasChildren(),"submenu data");
        invalid(()->WmMenuItem.command(1,null));
        invalid(()->WmMenuItem.checked(1,null,true));
        invalid(()->WmMenuItem.submenu(null,command));
        invalid(()->WmMenuItem.submenu("Empty"));
        invalid(()->WmMenuItem.submenu("Null array",(WmMenuItem[])null));
        invalid(()->WmMenuItem.submenu("Null child",command,null));
        System.out.println("PASS "+passed+" menu-data assertions; popup rendering/input checked separately.");
    }
    private static void sameData(WmMenuItem before,WmMenuItem after){
        check(before.id==after.id&&before.label.equals(after.label)&&before.enabled==after.enabled&&before.checked==after.checked&&before.separator==after.separator,"default copy preserves data");
        check(java.util.Arrays.equals(before.children(),after.children()),"default copy preserves child references");
    }
    private static void invalid(Attempt attempt){try{attempt.run();throw new AssertionError("Expected invalid menu data");}catch(IllegalArgumentException expected){passed++;}}
    private static void check(boolean value,String message){if(!value)throw new AssertionError(message);passed++;}
}
