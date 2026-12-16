var firestore = firebase.firestore();
const storage = firebase.storage();

var userdoc = localStorage.getItem('userDocId');
var UserID;

var docRef = firestore.collection("Userinfo").doc(userdoc);
var USERSAUTHDOCID = '';
var Userid;
var UserDoc;
var ShetiIndex = 1;
var currentSheti;
var CropName, CropCategory, CropDate, ShetiArea, ShetiVillage, ShetiTaluka, ShetiDistrict, ShetiType, ShetiUnit;
var validation_flag = false;
var UserType;
var IsPaidVersion = '';


var randomAdminEditUniqueId = Math.random().toString(36).slice(2);
console.log(randomAdminEditUniqueId)

docRef.get().then((doc) => {
    if (doc.exists) {
        IsPaidVersion = doc.data().isPaidUser;
        console.log(IsPaidVersion);
        //    document.getElementById("profile_pic")
        UserDoc = doc.id;
        NO_Profile(doc.data().userProfilePic, doc.data().userName)
        document.getElementById("User_Name").innerText = doc.data().userName
        document.getElementById("user_Full_Name").innerText = doc.data().userName
        document.getElementById("user_contact").innerText = doc.data().userContact
        document.getElementById("user_village").innerText = doc.data().village
        document.getElementById("user_tahsil").innerText = doc.data().tahsil
        document.getElementById("user_district").innerText = doc.data().district
        document.getElementById("user_age").innerText = doc.data().age
        document.getElementById("user_gender").innerText = doc.data().gender
        UserType = doc.data().userType

        Userid = doc.data().userID;
        USERSAUTHDOCID = doc.data().userID;
        console.log(USERSAUTHDOCID, Userid)
        localStorage.setItem('UserId', Userid);
        product(Userid);
        post(Userid);

    }
}).then(() => {

    UserID = localStorage.getItem('UserId');
    // console.log(UserID)
    var userInfoVari = firestore.collection("Sheti").where("userId", "==", UserID).orderBy("date", "asc")
    userInfoVari.get().then(function (querySnapshot) {
        if (querySnapshot.size == 0) {
            $("#Sheti_list").append(`<div id="NoProduct" style="width: 22rem;display: flex;justify-content: center;"> <lottie-player src="https://assets10.lottiefiles.com/packages/lf20_y6ilh1zw.json"  background="transparent"  speed="1.5"  style="width: 400px; height: 400px;"  loop autoplay></lottie-player> </div>
        `)
        }
        else {

        }

        console.log("querySnapshot.size", querySnapshot.size)

        querySnapshot.forEach((e) => {

            console.log("Data", e.data())
            // Sheti_Data[ShetiIndex++] = [e.data().crop,e.data().cropDate,e.data().farmArea,e.data().landTaluka,e.data().landType]

            $("#Sheti_list").append(`  <li class="list-group-item d-flex justify-content-between align-items-center flex-wrap" id="${e.id}" onclick="shetiInfo(this.id)">
        <h6 class="mb-0">Sheti${ShetiIndex++}</h6>                      
      </li>
      
`);


        })
    });

    console.log(USERSAUTHDOCID)

    if (IsPaidVersion === 'true') {
        document.getElementById('AssignPackageButton').classList.add('d-none');
        firebase.firestore().collection('Shops').where('userDocID', '==', USERSAUTHDOCID).get().then((querySnapshot) => {
            console.log(querySnapshot.size);
            if (querySnapshot.size === 0) {
                document.getElementById('ProductButtonCreate').classList.add('d-none');
                document.getElementById('ShopButtonCreate').classList.remove('d-none');
                document.getElementById('ShopButtonUpdate').classList.add('d-none');
            } else {
                document.getElementById('ProductButtonCreate').classList.remove('d-none');
                document.getElementById('ShopButtonCreate').classList.add('d-none');
                document.getElementById('ShopButtonUpdate').classList.remove('d-none');
            }
        });
    } else {
        document.getElementById('renderShopDetailsCard').classList.add('d-none');
        document.getElementById('AssignPackageButton').classList.remove('d-none');
        document.getElementById('ProductButtonCreate').classList.add('d-none');
    }
    renderPaidVersionSubscription();
    renderShopDetails();
    renderProducts();
    renderShopLeadUsers(USERSAUTHDOCID);

}).catch((error) => {
    console.log("Error getting document:", error);
});

var PackagesSubscription = [];

function renderPaidVersionSubscription() {
    firebase.firestore().collection('Packages').orderBy('discountPrice', 'asc').get().then((querySnapshot) => {
        $("#renderAssignPackages").empty();
        querySnapshot.forEach((doc) => {
            PackagesSubscription.push({
                id: doc.id,
                ...doc.data()
            })
        })
    }).then(() => {
        PackagesSubscription.forEach((Package) => {
            $("#renderAssignPackages").append(`
                <div class="col-12 col-xl-4 col-lg-4 col-md-12 col-sm-12 mb-3">
                    <div style="cursor: pointer; position: relative;" class="card border-3 card-hover-subscription shadow-sm rounded-0" id="renderCard-${Package.id}" onclick="clickToVerifySubscription('${Package.id}', '${Package.packageName}')">
                    <div class="d-flex align-items-center justify-content-center mx-2" style="width: 75px; height: 75px; background-color: ${Package.packageName === 'BASIC' ? '#00AF11' : (Package.packageName === 'PREMIUM' ? '#EBA900' : '#003599')}; box-shadow: 2px 2px 3px grey; color: white; border-radius: 0px 0px 25px 25px; font-size: 10px; font-weight: 700;" >
                        <div class="p-2">${Package.packageName}</div>
                    </div>
                        <div class="d-none" style="position: absolute; top: 10px; right: 10px; font-size: 20px;" id="${Package.id}-pack-check" >
                            <i class="fa-solid fa-circle-check fa-xl text-${Package.packageName}"></i>
                        </div>
                        <div class="card-body text-start" style="font-size: 12px;">
                            <div class="mb-1 mb-2 d-flex align-items-start justify-content-start"><i class="fa-solid fa-circle-check fa-sm mx-1 text-success"></i><span style="display: -webkit-box;-webkit-line-clamp: 5;-webkit-box-orient: vertical;overflow: hidden;text-overflow: ellipsis;">${Package.packageFeatures}</span></div>
                            <div class="mb-1 mb-2"><i class="fa-solid fa-circle-check fa-sm mx-1 text-success"></i> ${Package.validity.toUpperCase()} (<b>${Package.validityInDays} DAYS</b>)</div> 
                        </div>
                        <div class="card-footer bg-transparent d-flex align-items-center justify-content-between border-0 shadow-none rounded-0">
                            <div class="btn border-${Package.packageName} shadow-sm p-1 mt-1">
                                <div class="d-flex align-items-center justify-content-center">
                                    <sub style="font-size: 10px; text-decoration: line-through;">₹${Package.packagePrice}.00</sub>
                                    <div style="font-size: 20px; margin-left: 10px;">₹${Package.discountPrice}.00</div>
                                </div>
                            </div>
                            <button type="button" onclick="clickToVerifyThePaidVersion(this.id, '${Package.id}', '${Package.packageName}', ${Package.validityInDays})" id="VerifyThePaidVersion-${Package.id}" class="d-none mx-2 mt-1 btn btn-sm button-${Package.packageName} shadow-none rounded-3 d-none border-0">Select</button>
                        </div>
                    </div>
                </div>
            `);
        });
    })
}

function clickToVerifyThePaidVersion(btnID, id, name, validityInDays) {

    document.getElementById(btnID).innerHTML = '<i class="fas fa-spinner fa-spin mx-2"></i>';

    console.log(btnID, id, name, validityInDays);
    // Get the current date
    var currentDate = new Date();

    // Add validityInDays days to the current date
    currentDate.setDate(currentDate.getDate() + validityInDays);

    // Create a Firestore Timestamp object
    var subscriptionEndDate = firebase.firestore.Timestamp.fromDate(currentDate);

    console.log(currentDate, new Date());
    $("#bd-asspack-modal-lg").modal('hide');
    firestore.collection("Userinfo").doc(userdoc).update({
        isPaidUser: 'true',
        subscriptionEndDate: subscriptionEndDate,
        subscriptionPackage: name,
        subscriptionStartDate: firebase.firestore.Timestamp.fromDate(new Date()),
    }).then(function () {
        document.getElementById(btnID).innerHTML = 'Select';
        swal('Successfully...!', "Subscription information updated successfully", 'success').then(() => {
            window.location.reload();
        });
    }).catch(function (error) {
        console.error("Error updating subscription information: ", error);
    });

}


function clickToCloseThePackage() {
    // document.getElementById('VerifyThePaidVersion').classList.add('d-none');
    PackagesSubscription.forEach((pack) => {
        document.getElementById(`VerifyThePaidVersion-${pack.id}`).classList.add('d-none');
        document.getElementById(`${pack.id}-pack-check`).classList.add('d-none');
    });
}

function clickToVerifySubscription(id, name) {

    PackagesSubscription.forEach((pack) => {
        document.getElementById(`renderCard-${pack.id}`).classList.remove(`bg-${pack.packageName}`);
        document.getElementById(`VerifyThePaidVersion-${pack.id}`).classList.add('d-none');
        document.getElementById(`${pack.id}-pack-check`).classList.add('d-none');
    });

    document.getElementById(`renderCard-${id}`).classList.add(`bg-${name}`);
    document.getElementById(`VerifyThePaidVersion-${id}`).classList.remove('d-none');
    document.getElementById(`${id}-pack-check`).classList.remove('d-none');


}

function renderShopLeadUsers(shopUserID) {
    console.log(shopUserID)
    $("#LeadUsersList").html(``);
    // var renderShopOwnerID = '';
    firebase.firestore().collection('LeadUsers').orderBy('date', 'desc').where('ownerId', '==', shopUserID).get().then((querySnapshot) => {
        querySnapshot.forEach((leads) => {
            const id = leads.id;
            $("#LeadUsersList").append(`
                <div class="mx-2" id="${id}-parent" >
                    <div class="card border-2 shadow-none position-relative" style="width: 12.5rem; height: 250px;"> 
                        <img src="${leads.data().productImage ? leads.data().productImage : './img/logo.png'}" class="d-block w-100" style="width:100%; height: 150px; object-fit: cover;" alt="${leads.data().productName} slice">
                        <div class="card-body p-0 m-1">
                            <h6 class="text-center cut-name-ellipse" ><strong>${leads.data().productName}</strong></h6>
                            <div class="cut-name-ellipse">Name : ${leads.data().userName}</div>
                            <div class="cut-name-ellipse">Email : ${leads.data().userAddress}</div>
                            <div class="cut-name-ellipse">Contact : ${leads.data().userContact}</div>
                        </div>
                        <div style="position: absolute; top:10px; right:10px;">
                            <button type="button" class="btn btn-sm btn-danger float-right mr-2" id="${id}" onclick="deleteLeadUsers( '${leads.data().shopID}', '${id}')">
                                <i class="fas fa-trash"></i>
                            </button>
                        </div>
                    </div>
                </div>        
            `);
        })
    })

}

console.log(userdoc, UserID);


function deleteLeadUsers(shop, id) {
    console.log(shop, id);

    swal({
        title: "Are you sure?",
        text: "Do you want to Delete this Product",
        icon: "warning",
        buttons: !0,
        dangerMode: !0
    }).then(n => {
        n &&
            firebase.firestore().collection('LeadUsers').doc(id).delete()
                .then(function () {
                    let subsWrapper = document.getElementById(`${id}-parent`)
                    subsWrapper.remove();
                    swal("Successfull", "Lead User Deleted ", "success")
                }).catch(function (e) {
                    console.error("Error removing document: ", e)
                })
    })
}

function NO_Profile(params, params1) {
    if (params !== "") {

        document.getElementById("profile_pic").src = params;

    }
    else {
        var PriflePic;

        var english = /^[A-Za-z0-9]*$/;
        var check = params1

        if (english.test(check.charAt(0)) == true) {
            var UserName_Copy = (params1.match(/[a-zA-Z]/) || []).pop().toLowerCase();
            switch (UserName_Copy.charAt(0).toLowerCase()) {

                case 'a':
                    PriflePic = "./img/a.svg";
                    break;

                case 'b':
                    PriflePic = "./img/b.svg";
                    break;

                case 'c':
                    PriflePic = "./img/c.svg";
                    break;

                case 'd':
                    PriflePic = "./img/d.svg";
                    break;

                case 'e':
                    PriflePic = "./img/e.svg";
                    break;

                case 'f':
                    PriflePic = "./img/f.svg";
                    break;

                case 'g':
                    PriflePic = "./img/g.svg";
                    break;

                case 'h':
                    PriflePic = "./img/h.svg";
                    break;

                case 'i':
                    PriflePic = "./img/i.svg";
                    break;

                case 'j':
                    PriflePic = "./img/j.svg";
                    break;

                case 'k':
                    PriflePic = "./img/k.svg";
                    break;

                case 'l':
                    PriflePic = "./img/l.svg";
                    break;

                case 'm':
                    PriflePic = "./img/m.svg";
                    break;

                case 'n':
                    PriflePic = "./img/n.svg";
                    break;

                case 'o':
                    PriflePic = "./img/o.svg";
                    break;

                case 'p':
                    PriflePic = "./img/p.svg";
                    break;

                case 'q':
                    PriflePic = "./img/q.svg";
                    break;

                case 'r':
                    PriflePic = "./img/r.svg";
                    break;

                case 's':
                    PriflePic = "./img/s.svg";
                    break;

                case 't':
                    PriflePic = "./img/t.svg";
                    break;

                case 'u':
                    PriflePic = "./img/u.svg";
                    break;

                case 'v':
                    PriflePic = "./img/v.svg";
                    break;

                case 'w':
                    PriflePic = "./img/w.svg";
                    break;

                case 'x':
                    PriflePic = "./img/x.svg";
                    break;

                case 'y':
                    PriflePic = "./img/y.svg";
                    break;

                case 'z':
                    PriflePic = "./img/z.svg";
                    break;

            }
        }
        else {
            PriflePic = "./img/person.svg";
        }
        document.getElementById("profile_pic").src = PriflePic;

    }
}

function product(params) {
    // console.log("USer Data",document.getElementById("productList"))


    firestore.collection("ECommerce").where("ownerId", "==", params).limit(6)
        .get()
        .then((querySnapshot) => {

            querySnapshot.forEach((doc) => {
                // doc.data() is never undefined for query doc snapshots

                $("#productList").append(`<div id="${doc.id}" class="col" style="display: flex;">
            <div class="card h-20" style="width: 20rem;margin-right: 1rem;">
                <div class="card-body">
               
                <div id="Product_title" style="display: flex;justify-content: space-between;">
        
                <h6 class="d-flex align-items-center mb-3">${doc.data().title}</h6>
                </div>
                <span>${moment(doc.data().date.toDate()).format('LL')}</span>
                <img src="${doc.data().image}" class="rounded " alt="Responsive image" style="width: 288px;height=288px">
            </div>
            <div id="utilities" style="
            display: flex;
            justify-content: space-around;
            margin-bottom: 1rem;
        
          
        ">
                <a  class="btn btn-info btn-icon-split" id="${doc.id}" onclick= "openProductInfo(this.id)" >
                    <span  class="icon text-white-50" >
                        <i class="fas fa-info-circle"></i>
                    </span>
                    <span class="text" style="color: white">View</span>
                </a>
                <a  class="btn btn-danger btn-icon-split" id="${doc.id}" onclick = "deleteproduct(this.id)">
                    <span class="icon text-white-50">
                        <i class="fas fa-trash"></i>
                    </span>
                    <span class="text" style="color: white">Remove</span>
                </a>
            </div>
            </div>
            
        </div>`)
            });

            document.getElementById("LoadingCircle").style.display = "none";
            document.getElementById("profile_pic").style.display = "";
        }).then(() => {
            if (document.getElementById("productList").childElementCount == 0) {
                $("#productList").append(`<div id="NoProduct" style="width: 200rem;display: flex;justify-content: center;"> <lottie-player src="https://assets10.lottiefiles.com/packages/lf20_y6ilh1zw.json"  background="transparent"  speed="1.5"  style="width: 400px; height: 400px;"  loop autoplay></lottie-player> </div>
            `)
            }
            else {

            }
        })
        .catch((error) => {
            console.log("Error getting documents: ", error);
        });


}
function post(params) {


    firestore.collection("postFeedData").where("uid", "==", params).limit(6)
        .get()
        .then((querySnapshot) => {

            querySnapshot.forEach((doc) => {
                // doc.data() is never undefined for query doc snapshots

                $("#postList").append(`<div id="${doc.id}" class="col" style="display: flex;">
            <div class="card h-20" style="width: 20rem;margin-right: 1rem;">
                <div class="card-body">
                <div id="Product_title" style="display: flex;justify-content: space-between;">
                </div>
                <span>${moment(doc.data().date.toDate()).format('LL')}</span>
                <img src="${doc.data().imgUri}" class="rounded " alt="Responsive image" style="width: 288px;height:288px">
                <p> ${doc.data().caption} </p>
                <div id="utilities" style="
            display: flex;
            justify-content: space-evenly;
            margin-top: 2rem;
            
        
          
        ">
        <a id="${doc.id}" class="btn btn-info btn-circle btn-lg" onclick = "openPostInfo(this.id)">
        <i class="fas fa-info-circle"></i>
        </a>        
        <a id="${doc.id}" class="btn btn-danger btn-circle btn-lg" onclick = "deletepost(this.id)" >
                 <i class="fas fa-trash"></i>
        </a>
            </div>
            </div>
            </div>
            
        </div>`)
            });
        }).then(() => {
            if (document.getElementById("postList").childElementCount == 0) {
                $("#postList").append(`<div id="NoProduct" style="width: 200rem;display: flex;justify-content: center;"> <lottie-player src="https://assets10.lottiefiles.com/packages/lf20_y6ilh1zw.json"  background="transparent"  speed="1.5"  style="width: 400px; height: 400px;"  loop autoplay></lottie-player> </div>
            `)
            }
            else {

            }
        })
        .catch((error) => {
            console.log("Error getting documents: ", error);
        });



}

function openProductInfo(params) {
    console.log("this is modal fucntiom")
    var ECommerceDocRef = firestore.collection("ECommerce").doc(params);
    ECommerceDocRef.get().then((doc) => {
        if (doc.exists) {
            //    document.getElementById("profile_pic")
            var PriflePic;

            var english = /^[A-Za-z0-9]*$/;
            var check = doc.data().userName


            if (doc.data().userProfilePic == "") {

                if (english.test(check.charAt(0)) == true) {
                    var UserName_Copy = (doc.data().userName.match(/[a-zA-Z]/) || []).pop().toLowerCase();
                    switch (UserName_Copy.charAt(0).toLowerCase()) {

                        case 'a':
                            PriflePic = "./imges/a.svg";
                            break;

                        case 'b':
                            PriflePic = "./imges/b.svg";
                            break;

                        case 'c':
                            PriflePic = "./imges/c.svg";
                            break;

                        case 'd':
                            PriflePic = "./imges/d.svg";
                            break;

                        case 'e':
                            PriflePic = "./imges/e.svg";
                            break;

                        case 'f':
                            PriflePic = "./imges/f.svg";
                            break;

                        case 'g':
                            PriflePic = "./imges/g.svg";
                            break;

                        case 'h':
                            PriflePic = "./imges/h.svg";
                            break;

                        case 'i':
                            PriflePic = "./imges/i.svg";
                            break;

                        case 'j':
                            PriflePic = "./imges/j.svg";
                            break;

                        case 'k':
                            PriflePic = "./imges/k.svg";
                            break;

                        case 'l':
                            PriflePic = "./imges/l.svg";
                            break;

                        case 'm':
                            PriflePic = "./imges/m.svg";
                            break;

                        case 'n':
                            PriflePic = "./imges/n.svg";
                            break;

                        case 'o':
                            PriflePic = "./imges/o.svg";
                            break;

                        case 'p':
                            PriflePic = "./imges/p.svg";
                            break;

                        case 'q':
                            PriflePic = "./imges/q.svg";
                            break;

                        case 'r':
                            PriflePic = "./imges/r.svg";
                            break;

                        case 's':
                            PriflePic = "./imges/s.svg";
                            break;

                        case 't':
                            PriflePic = "./imges/t.svg";
                            break;

                        case 'u':
                            PriflePic = "./imges/u.svg";
                            break;

                        case 'v':
                            PriflePic = "./imges/v.svg";
                            break;

                        case 'w':
                            PriflePic = "./imges/w.svg";
                            break;

                        case 'x':
                            PriflePic = "./imges/x.svg";
                            break;

                        case 'y':
                            PriflePic = "./imges/y.svg";
                            break;

                        case 'z':
                            PriflePic = "./imges/z.svg";
                            break;

                    }
                }
                else {
                    PriflePic = "./imges/person.svg";
                }
            }
            else {
                PriflePic = doc.data().userProfilePic

            }
            document.getElementById("product_tile").innerText = doc.data().title
            document.getElementById("product-post-img").src = doc.data().image
            document.getElementById("product-discription").innerHTML = doc.data().description
            document.getElementById("product-price").innerText = doc.data().price
            document.getElementById("discount-price").innerHTML = doc.data().discountPrice
            document.getElementById("discount-in-percent").innerText = doc.data().discount
            document.getElementById("quantity").innerText = doc.data().quantity

        }
    }).catch((error) => {
        console.log("Error getting document:", error);
    });


    $('#viewProductModelPost').modal();



}

function openPostInfo(params) {
    console.log("this is modal fucntiom")
    var PostDocRef = firestore.collection("postFeedData").doc(params);
    PostDocRef.get().then((doc) => {
        if (doc.exists) {
            // document.getElementById("modal-date").innerText = moment(doc.data().date.toDate()).format('LL');
            document.getElementById("modal-post-img").src = doc.data().imgUri;
            document.getElementById("modal-post-caption").innerText = doc.data().caption;
            $('#viewpost').modal();

        }
    }).catch((error) => {
        console.log("Error getting document:", error);
    });

}

deletepost = (id) => {

    swal({
        title: "Are you sure?",
        text: "Do you want to Delete this Post",
        icon: "warning",
        buttons: !0,
        dangerMode: !0
    }).then(n => {
        n && firestore.collection("postFeedData").doc(`${id}`).delete()


            .then(function () {
                let subsWrapper = document.getElementById(`${id}`)
                subsWrapper.remove();
                swal("Successfull", "Post Deleted ", "success")
            }).catch(function (e) {
                console.error("Error removing document: ", e)
            })
    })
}
deleteproduct = (id) => {

    swal({
        title: "Are you sure?",
        text: "Do you want to Delete this Product",
        icon: "warning",
        buttons: !0,
        dangerMode: !0
    }).then(n => {
        n && firestore.collection("postFeedData").doc(`${id}`).delete()


            .then(function () {
                let subsWrapper = document.getElementById(`${id}`)
                subsWrapper.remove();
                swal("Successfull", "Product Deleted ", "success")
            }).catch(function (e) {
                console.error("Error removing document: ", e)
            })
    })
}


function edit_profile() {
    var UA_e = document.getElementById("user_Full_Name").innerText
    var UC_e = document.getElementById("user_contact").innerText
    var UV_e = document.getElementById("user_village").innerText
    var UT_e = document.getElementById("user_tahsil").innerText
    var UD_e = document.getElementById("user_district").innerText
    var Uage = document.getElementById("user_age").innerText
    var Ugender = document.getElementById("user_gender").innerText
    console.log("Data", UA_e);


    document.getElementById("user_age_gender").style.display = "";
    document.getElementById("user_age_update").style.display = "";
    document.getElementById("user_gender").style.display = "";
    document.getElementById("update_profile_button").style.display = "";
    document.getElementById("cancel_update_profile_button").style.display = "";
    document.getElementById("user_Full_Name_update").style.display = "";
    document.getElementById("user_contact_update").style.display = "";
    // document.getElementById("user_village_update").style.display = "";
    // document.getElementById("user_tahsil_update").style.display = "";
    // document.getElementById("user_district_update").style.display = ""; 
    document.getElementById("Vibhag_row").style.display = "";
    document.getElementById("vibhagHR").style.display = "";

    document.getElementById("District_Dropdown_button_E").style.display = "";
    document.getElementById("Taluka_Dropdown_Button_E").style.display = "";
    document.getElementById("village_Dropdown_button_E").style.display = "";


    document.getElementById("user_Full_Name").style.display = "none";
    document.getElementById("user_contact").style.display = "none";
    document.getElementById("user_village").style.display = "none";
    document.getElementById("user_tahsil").style.display = "none";
    document.getElementById("user_district").style.display = "none";
    document.getElementById("user_age").style.display = "none"
    document.getElementById("user_gender").style.display = "none"


    document.getElementById("user_Full_Name_update").value = UA_e;
    document.getElementById("user_contact_update").value = UC_e;
    document.getElementById("District_Dropdown_button_E").innerText = UD_e;
    document.getElementById("Taluka_Dropdown_Button_E").innerText = UT_e;
    document.getElementById("village_Dropdown_button_E").innerText = UV_e;
    document.getElementById("user_age_update").value = Uage
    document.getElementById("user_age_gender").innerText = Ugender
    document.getElementById("Vibhag_row").style.display = "";
    document.getElementById("vibhagHR").style.display = "";



    // document.getElementById("user_village_update").value = UV_e;
    // document.getElementById("user_tahsil_update").value = UT_e;
    // document.getElementById("user_district_update").value = UD_e;

}

$("#gender_Menu").on('click', '.dropdown-item', function () {

    // alert("In gender DropDown",)
    console.log("In[0]", this.innerText)

    document.getElementById("user_age_gender").innerText = this.innerText

    $("#user_age_gender").dropdown('toggle');

})

function update_profile() {


    var UA = document.getElementById("user_Full_Name_update").value
    var UC = document.getElementById("user_contact_update").value
    var UV = document.getElementById("village_Dropdown_button_E").innerText
    var UT = document.getElementById("Taluka_Dropdown_Button_E").innerText
    var UD = document.getElementById("District_Dropdown_button_E").innerText
    var UpdateAge = document.getElementById("user_age_update").value
    var updateGender = document.getElementById("user_age_gender").innerText
    console.log("userInfo", updateGender);

    firestore.collection("Userinfo").doc(UserDoc).update({
        userName: UA,
        userContact: UC,
        village: UV,
        tahsil: UT,
        district: UD,
        age: UpdateAge,
        gender: updateGender

    }).then(function () {

        document.getElementById("user_age_update").style.display = "none"
        document.getElementById("user_age_gender").style.display = "none";
        document.getElementById("user_age").style.display = "";
        document.getElementById("user_gender").style.display = "";
        document.getElementById("cancel_update_profile_button").style.display = "none";
        document.getElementById("update_profile_button").style.display = "none";
        document.getElementById("user_Full_Name_update").style.display = "none";
        document.getElementById("user_contact_update").style.display = "none";
        document.getElementById("Vibhag_row").style.display = "";
        document.getElementById("vibhagHR").style.display = "";
        document.getElementById("District_Dropdown_button_E").style.display = "";
        document.getElementById("Taluka_Dropdown_Button_E").style.display = "";
        document.getElementById("village_Dropdown_button_E").style.display = "";
        // document.getElementById("user_village_update").style.display = "none";
        // document.getElementById("user_tahsil_update").style.display = "none";
        // document.getElementById("user_district_update").style.display = "none";
        document.getElementById("user_Full_Name").style.display = "";
        document.getElementById("user_contact").style.display = "";
        document.getElementById("user_village").style.display = "";
        document.getElementById("user_tahsil").style.display = "";
        document.getElementById("user_district").style.display = "";
        swal("Successfull!", "Group Member Updated Successfully", "success")
    }).then(() => {
        // location.reload();
    }).catch(function (e) {
        console.log("Error:" + e)
    })

}

function cancel(params) {

    document.getElementById("update_profile_button").style.display = "none";
    document.getElementById("cancel_update_profile_button").style.display = "none";
    document.getElementById("user_Full_Name_update").style.display = "none";
    document.getElementById("user_contact_update").style.display = "none";
    // document.getElementById("user_village_update").style.display = "none";
    // document.getElementById("user_tahsil_update").style.display = "none";
    // document.getElementById("user_district_update").style.display = "none";
    document.getElementById("user_Full_Name").style.display = "";
    document.getElementById("user_contact").style.display = "";
    document.getElementById("user_village").style.display = "";
    document.getElementById("user_tahsil").style.display = "";
    document.getElementById("user_district").style.display = "";

    document.getElementById("District_Dropdown_button_E").style.display = "none";
    document.getElementById("Taluka_Dropdown_Button_E").style.display = "none";
    document.getElementById("village_Dropdown_button_E").style.display = "none";
    document.getElementById("Vibhag_row").style.display = "none";
    document.getElementById("vibhagHR").style.display = "none";
}

function shetiInfo(params) {

    currentSheti = params
    var shetiInfo = firestore.collection("Sheti").doc(params);
    // document.getElementById("CropImg_other").style.display = ""
    document.getElementById("CropName_other").style.display = ""
    document.getElementById("CropCategory_other").style.display = ""
    document.getElementById("ShowCropDate_other").style.display = ""
    document.getElementById("FarmArea_other").style.display = ""
    document.getElementById("Village_other").style.display = ""
    document.getElementById("Taluka_other").style.display = ""
    document.getElementById("District_other").style.display = ""
    document.getElementById("Landtype_other").style.display = ""
    document.getElementById("Unit_other").style.display = ""
    document.getElementById("exampleFormControlLable_Edit_Sheti_Info").style.display = "none"
    document.getElementById("exampleFormControlFile1_Edit_Sheti_Info").style.display = "none"

    document.getElementById("User_Peka_filter").style.display = "none"
    document.getElementById("User_Peka_Sub_filter").style.display = "none"
    document.getElementById("dropdown_coins").style.display = "none"
    document.getElementById("Dist_Dist").style.display = "none"
    document.getElementById("Dist_Tal").style.display = "none"
    document.getElementById("Dist_vill").style.display = "none"

    document.getElementById("E_ShowCropDate").style.display = "none"
    document.getElementById("E_FarmArea").style.display = "none"
    // document.getElementById("E_Village").style.display = "none"  
    // document.getElementById("E_Taluka").style.display = "none"
    // document.getElementById("E_District").style.display = "none"
    document.getElementById("E_Landtype").style.display = "none"
    document.getElementById("E_Unit").style.display = "none"

    shetiInfo.get().then((doc) => {
        if (doc.exists) {
            console.log("Data", doc.data());
            // document.getElementById("modal-date").innerText = moment(doc.data().date.toDate()).format('LL');
            document.getElementById("CropImg_other").src = doc.data().pikImage
            document.getElementById("CropName_other").value = doc.data().crop
            document.getElementById("CropCategory_other").value = doc.data().cropMainCat
            document.getElementById("ShowCropDate_other").value = doc.data().cropDateString
            document.getElementById("FarmArea_other").value = doc.data().farmArea
            document.getElementById("Village_other").value = doc.data().village
            document.getElementById("Taluka_other").value = doc.data().tahsil
            document.getElementById("District_other").value = doc.data().district
            document.getElementById("Landtype_other").value = doc.data().landType
            document.getElementById("Unit_other").value = doc.data().selectedFarmAreaUnit


            $('#ShetiInfo_Modal').modal();


        }
    }).catch((error) => {
        console.log("Error getting document:", error);
    });

}

function Open_Add_SHeti(params) {


    console.log("UserType", UserType)

    $('#Add_ShetiInfo_Modal').modal();
}

function Add_Sheti(params) {

    CropName = document.getElementById("CROP_DROPDOWN_Button").innerText
    CropCategory = document.getElementById("CROP_CATEGORY_Button").innerText
    CropDate = document.getElementById("AddCropDate").value
    ShetiArea = document.getElementById("AddFarmArea").value
    ShetiVillage = document.getElementById("village_Dropdown_button").innerText
    ShetiTaluka = document.getElementById("Taluka_Dropdown_Button").innerText
    ShetiDistrict = document.getElementById("District_Dropdown_button").innerText
    ShetiType = document.getElementById("landtype").value
    ShetiUnit = document.getElementById("AddUnit").value
    CropImage = document.getElementById("exampleFormControlFile1_sub").value


    console.log("CropName:", CropName.trim() == "पीक", "CropCategory:", CropCategory, "CropDate", CropDate, "ShetiArea", ShetiArea, "ShetiVillage", ShetiVillage, "ShetiTaluka", ShetiTaluka, "ShetiDistrict", ShetiDistrict, "ShetiType", ShetiType, "ShetiUnit", ShetiUnit, CropImage)

    if (CropName.trim() === "पीक") {

        validation_flag = true;
        document.getElementById("pik").style.display = "";

    } else {
        validation_flag = false;
        document.getElementById("pik").style.display = "none";
    }

    if (CropCategory.trim() === "पीक Category") {

        validation_flag = true;
        document.getElementById("CROP_CATEGORY_Span").style.display = "";

    } else {
        validation_flag = false;
        document.getElementById("CROP_CATEGORY_Span").style.display = "none";
    }
    if (CropDate === "") {
        validation_flag = true;
        document.getElementById("cdate").style.display = "";

    } else {
        document.getElementById("cdate").style.display = "none";
        validation_flag = false;
    }
    if (ShetiArea === "" || ShetiUnit === "Choose...") {
        validation_flag = true;
        document.getElementById("farmarea").style.display = "";
    } else {
        validation_flag = false;
        document.getElementById("farmarea").style.display = "none";
    }
    if (ShetiVillage.trim() === "गाव") {
        validation_flag = true;

        document.getElementById("village_Span").style.display = "";
    } else {
        validation_flag = false;
        document.getElementById("village_Span").style.display = "none";
    }
    if (ShetiTaluka.trim() === "तालुका") {
        validation_flag = true;
        document.getElementById("taluka").style.display = "";
    } else {
        validation_flag = false;
        document.getElementById("taluka").style.display = "none";
    }
    if (ShetiDistrict.trim() === "जिल्हा") {
        validation_flag = true;
        document.getElementById("district").style.display = "";
    } else {
        validation_flag = false;
        document.getElementById("district").style.display = "none";
    }
    if (ShetiType === "Choose...") {
        validation_flag = true;
        document.getElementById("landtype123").style.display = "";
    } else {
        validation_flag = false;
        document.getElementById("landtype123").style.display = "none";
    }
    if (CropImage === "") {
        validation_flag = true;
        document.getElementById("img_span").style.display = "";
    } else {
        validation_flag = false;
        document.getElementById("img_span").style.display = "none";
    }

    if (validation_flag == false) {

        var ImgUrl_Sub;

        const ref = firebase.storage().ref();
        const file = document.querySelector('#exampleFormControlFile1_sub').files[0]
        console.log("filename", file);
        const name = file.name;
        const metadata = {
            contentType: file.type
        };
        const task = ref.child('CommodityImages/' + name).put(file, metadata);
        task
            .then(snapshot => snapshot.ref.getDownloadURL())
            .then((url) => {
                console.log(url);
                ImgUrl_Sub = url
            }).then(() => {

                firestore.collection('Sheti').add({
                    crop: CropName,
                    cropDate: firebase.firestore.Timestamp.fromDate(new Date(moment(CropDate))),
                    cropDateString: moment(CropDate).format("DD/MM/YYY"),
                    cropMainCat: CropCategory,
                    landType: ShetiType,
                    farmArea: Number(ShetiArea),
                    village: ShetiVillage,
                    tahsil: ShetiTaluka,
                    district: ShetiDistrict,
                    userId: UserID,
                    pikImage: ImgUrl_Sub,
                    selectedFarmAreaUnit: ShetiUnit,
                    date: firebase.firestore.Timestamp.fromDate(new Date()).toDate(),
                    UserType: UserType

                }).then(() => {

                    alert("ShetiAdded Sucessfully");
                    document.getElementById("CROP_DROPDOWN_Button").innerText = "पीक"
                    document.getElementById("CROP_CATEGORY_Button").innerText = "पीक Category"
                    document.getElementById("AddCropDate").value = ""
                    document.getElementById("AddFarmArea").value = ""
                    document.getElementById("Vibhag_DROPDOWN_button").innerText = "विभाग"
                    document.getElementById("village_Dropdown_button").innerText = "गाव"
                    document.getElementById("Taluka_Dropdown_Button").innerText = "तालुका"
                    document.getElementById("District_Dropdown_button").innerText = "जिल्हा"
                    document.getElementById("landtype").value = "Choose..."
                    document.getElementById("AddUnit").value = "Choose..."

                }).then(() => {
                    location.reload();
                })


            })


        $('#Add_ShetiInfo_Modal').modal('hide')

    }




    // var ImgUrl_Sub;

    // const ref = firebase.storage().ref();
    // const file = document.querySelector('#exampleFormControlFile1_sub').files[0]
    // console.log("filename",file);
    // const name =  file.name;
    // const metadata = {
    // contentType: file.type
    // };
    // const task = ref.child('CommodityImages/' + name).put(file, metadata);
    // task
    // .then(snapshot => snapshot.ref.getDownloadURL())
    // .then((url) => {
    // console.log(url);
    // ImgUrl_Sub = url
    // }).then(()=>{

    //     firestore.collection('Sheti').add({
    //         crop:CropName,
    //         cropDate: firebase.firestore.Timestamp.fromDate(new Date(moment(CropDate).format("LL"))).toDate(),
    //         cropMainCat:CropCategory,
    //         landType:ShetiType,
    //         farmArea:Number(ShetiArea),
    //         village:ShetiVillage,
    //         tahsil:ShetiTaluka,
    //         district:ShetiDistrict,
    //         userId:UserID,
    //         pikImage:ImgUrl_Sub,
    //         selectedFarmAreaUnit:ShetiUnit,
    //         date : firebase.firestore.Timestamp.fromDate(new Date()).toDate(),

    //     }).then(()=>{

    // alert("ShetiAdded Sucessfully");
    //         document.getElementById("AddCropName").value = "" 
    //         document.getElementById("AddCropCategory").value = ""
    //         document.getElementById("AddCropDate").value = ""
    //         document.getElementById("AddFarmArea").value = ""  
    //         document.getElementById("AddVillage").value = ""  
    //         document.getElementById("AddTaluka").value = ""  
    //         document.getElementById("AddDistrict").value = ""  
    //         document.getElementById("AddLandtype").value = ""
    //         document.getElementById("AddUnit").value = "" 
    //     })


    // })


}

function Edit_Sheti(params) {

    document.getElementById("CropName_other").style.display = "none"
    document.getElementById("CropCategory_other").style.display = "none"
    document.getElementById("ShowCropDate_other").style.display = "none"
    document.getElementById("FarmArea_other").style.display = "none"
    document.getElementById("Village_other").style.display = "none"
    document.getElementById("Taluka_other").style.display = "none"
    document.getElementById("District_other").style.display = "none"
    document.getElementById("Landtype_other").style.display = "none"

    document.getElementById("Update_Sheti_Button").style.display = ""
    document.getElementById("Unit_other").style.display = "none"
    // document.getElementById("E_CropName").style.display = "" 
    // document.getElementById("E_CropCategory").style.display = ""

    document.getElementById("User_Peka_filter").style.display = ""
    document.getElementById("User_Peka_Sub_filter").style.display = ""
    document.getElementById("User_Peka").style.display = ""
    document.getElementById("User_Peka_Sub_Pika").style.display = ""
    document.getElementById("Dist_Dist").style.display = ""
    document.getElementById("Dist_Tal").style.display = ""
    document.getElementById("Dist_vill").style.display = ""
    document.getElementById("Vibhag_group").style.display = ""
    document.getElementById("dropdown_coins").style.display = ""
    document.getElementById("E_ShowCropDate").style.display = ""
    document.getElementById("E_FarmArea").style.display = ""

    // document.getElementById("E_Village").style.display = ""  
    // document.getElementById("E_Taluka").style.display = ""
    // document.getElementById("E_District").style.display = ""
    document.getElementById("E_Landtype").style.display = ""
    document.getElementById("E_Unit").style.display = ""
    document.getElementById("exampleFormControlLable_Edit_Sheti_Info").style.display = ""
    document.getElementById("exampleFormControlFile1_Edit_Sheti_Info").style.display = ""

    document.getElementById("User_Peka_Sub_filter").innerHTML = document.getElementById("CropName_other").value
    document.getElementById("User_Peka_filter").innerHTML = document.getElementById("CropCategory_other").value
    document.getElementById("AddCropDate_Edit").value = document.getElementById("ShowCropDate_other").value
    document.getElementById("E_FarmArea").value = document.getElementById("FarmArea_other").value
    document.getElementById("village").innerHTML = document.getElementById("Village_other").value
    document.getElementById("Tahasil").innerHTML = document.getElementById("Taluka_other").value
    document.getElementById("District_Drop_Down").innerHTML = document.getElementById("District_other").value
    document.getElementById("E_Landtype_1").value = document.getElementById("Landtype_other").value
    document.getElementById("E_Unit").value = document.getElementById("Unit_other").value





}

function Update_Sheti_Info(params) {
    var ImgUrl_Sub;

    var CropName = document.getElementById("User_Peka_Sub_Pika").innerText
    var CropCategory = document.getElementById("User_Peka_filter").innerText
    var CropDate = document.getElementById("AddCropDate_Edit").value
    var ShetiArea = document.getElementById("E_FarmArea").value
    var ShetiVillage = document.getElementById("village").innerText
    var ShetiTaluka = document.getElementById("Tahasil").innerText
    var ShetiDistrict = document.getElementById("District_Drop_Down").innerText
    var ShetiType = document.getElementById("E_Landtype_1").value
    var ShetiUnit = document.getElementById("E_Unit").value

    console.log("Local Time", CropDate)
    console.log("Timestamp", firebase.firestore.Timestamp.fromDate(new Date(moment(CropDate))))

    const ref = firebase.storage().ref();

    const file = document.querySelector('#exampleFormControlFile1_Edit_Sheti_Info').files[0]
    if (file === undefined) {
        // alert("Blank");
        // moment(CropDate).format('DD/MM/YYYY')
        firestore.collection('Sheti').doc(currentSheti).update({
            crop: CropName,
            cropDate: firebase.firestore.Timestamp.fromDate(new Date(moment(CropDate))),
            cropDateString: moment(CropDate).format("DD/MM/YYYY"),
            landType: ShetiType,
            farmArea: Number(ShetiArea),
            village: ShetiVillage,
            tahsil: ShetiTaluka,
            district: ShetiDistrict,
            userId: UserID,
            selectedFarmAreaUnit: ShetiUnit,
            date: firebase.firestore.Timestamp.fromDate(new Date()).toDate()
        }).then(() => {

            alert("ShetiUpdatedSucessfully");
            document.getElementById("Update_Sheti_Button").style.display = "none"
            // document.getElementById("AddCropName").value = "" 
            // document.getElementById("AddCropCategory").value = ""
            // document.getElementById("AddCropDate").value = ""
            // document.getElementById("AddFarmArea").value = ""  
            // document.getElementById("AddVillage").value = ""  
            // document.getElementById("AddTaluka").value = ""  
            // document.getElementById("AddDistrict").value = ""  
            // document.getElementById("AddLandtype").value = ""
            // document.getElementById("AddUnit").value = "" 
        })
    }
    else {
        // alert("File");
        const name = file.name;
        const metadata = {
            contentType: file.type
        };
        const task = ref.child('CommodityImages/' + name).put(file, metadata);
        task
            .then(snapshot => snapshot.ref.getDownloadURL())
            .then((url) => {
                console.log(url);
                ImgUrl_Sub = url
            }).then(() => {
                firestore.collection('Sheti').doc(currentSheti).update({
                    crop: CropName.trim(),
                    cropDate: firebase.firestore.Timestamp.fromDate(new Date(moment(CropDate))),
                    cropDateString: moment(CropDate).format("DD/MM/YYYY"),
                    cropMainCat: CropCategory.trim(),
                    landType: ShetiType.trim(),
                    farmArea: ShetiArea,
                    village: ShetiVillage.trim(),
                    tahsil: ShetiTaluka.trim(),
                    district: ShetiDistrict.trim(),
                    userId: UserID,
                    pikImage: ImgUrl_Sub,
                    selectedFarmAreaUnit: ShetiUnit,
                    date: firebase.firestore.Timestamp.fromDate(new Date()).toDate(),

                }).then(() => {

                    alert("ShetiUpdatedSucessfully");
                    // document.getElementById("AddCropName").value = "" 
                    // document.getElementById("AddCropCategory").value = ""
                    // document.getElementById("AddCropDate").value = ""
                    // document.getElementById("AddFarmArea").value = ""  
                    // document.getElementById("AddVillage").value = ""  
                    // document.getElementById("AddTaluka").value = ""  
                    // document.getElementById("AddDistrict").value = ""  
                    // document.getElementById("AddLandtype").value = ""
                    // document.getElementById("AddUnit").value = "" 
                })
            })
    }



}

$(function () {
    $('#datepicker').datepicker();
    $('#datepicker1').datepicker();
    $('#E_ShowCropDate').datepicker();

});




let search_Main_Category = document.getElementById("searchCoin4")

//Find every item inside the dropdown
let Main_Category_items = document.getElementById("menuItems-MainCatgory");

function buildDropDown_Main_cat(values) {
    let contents = []
    for (let MainCategory of values) {
        contents.push(`<input type="button" id="dropdown-item-MainCategory" class="dropdown-item"  type="button" value="${MainCategory}" onclick="Get_Pika_Sub_Category(this.value,'Main_Cat')" />`)
    }
    $('#menuItems-MainCatgory').append(contents.join(""))

    //Hide the row that shows no items were found
    $('#empty').hide()
}



//Capture the event when user types into the search box
search_Main_Category.addEventListener('input', function () {


    filter_Main_Cat(search_Main_Category.value.trim().toLowerCase())
})

//For every word entered by the user, check if the symbol starts with that word
//If it does show the symbol, else hide it
function filter_Main_Cat(word) {
    let length = Main_Category_items.children.length
    let collection = []
    let hidden = 0
    for (let i = 0; i < length; i++) {
        if (Main_Category_items.children[i].value.toLowerCase().startsWith(word)) {
            $(Main_Category_items.children[i]).show()
        }
        else {
            $(Main_Category_items.children[i]).hide()
            hidden++
        }
    }

    //If all items are hidden, show the empty view
    if (hidden === length) {
        $('#empty').show()
    }
    else {
        $('#empty').hide()
    }
}

//If the user clicks on any item, set the title of the button as the text of the item
$('#menuItems-MainCatgory').on('click', '.dropdown-item', function () {

    $('#User_Peka_filter').text($(this)[0].value)
    $("#User_Peka_filter").dropdown('toggle');

})

let Search_CROP_CATEGORY = document.getElementById("search_CROP_CATEGORY")

//Find every item inside the dropdown
let Main_CROP_CATEGORY_items = document.getElementById("menuItems-CROP_CATEGORY");

function buildDropDown_CROP_CATEGORY(values) {
    let contents = []
    for (let CROP_CATEGORY of values) {
        contents.push(`<input type="button" id="dropdown-item-MainCategory" class="dropdown-item"  type="button" value="${CROP_CATEGORY}" onclick="Get_CROP_List(this.value,'Main_Cat')" />`)
    }
    $('#menuItems-CROP_CATEGORY').append(contents.join(""))

    //Hide the row that shows no items were found
    $('#empty').hide()
}



var CROP_CATEGORY_list = [];
var CROP_CATEGORY_list_index = 0;
var CROP_LIST = [];
var CROP_LIST_index = 0;
var VIBHAG_List = [];
var VIBHAG_List_index = 0;
var DISTRICT_List = [];
var DISTRICT_List_index = 0;
var TALUKA_List = [];
var TALUKA_List_index = 0;
var VILLAGE_List = [];
var VILLAGE_List_index = 0;

var VIBHAG_List_E = [];
var VIBHAG_List_index_E = 0;

var DISTRICT_List_E = [];
var DISTRICT_List_index_E = 0;

var VILLAGE_List_E = [];
var VILLAGE_List_index_E = 0;

var TALUKA_List_E = [];
var TALUKA_List_index_E = 0;


//Capture the event when user types into the search box
Search_CROP_CATEGORY.addEventListener('input', function () {


    filter_Main_Cat(Search_CROP_CATEGORY.value.trim().toLowerCase())
})

//For every word entered by the user, check if the symbol starts with that word
//If it does show the symbol, else hide it
function filter_Main_Cat(word) {
    let length = Main_CROP_CATEGORY_items.children.length
    let collection = []
    let hidden = 0
    for (let i = 0; i < length; i++) {
        if (Main_CROP_CATEGORY_items.children[i].value.toLowerCase().startsWith(word)) {
            $(Main_CROP_CATEGORY_items.children[i]).show()
        }
        else {
            $(Main_CROP_CATEGORY_items.children[i]).hide()
            hidden++
        }
    }

    //If all items are hidden, show the empty view
    if (hidden === length) {
        $('#empty').show()
    }
    else {
        $('#empty').hide()
    }
}

//If the user clicks on any item, set the title of the button as the text of the item
$('#menuItems-CROP_CATEGORY').on('click', '.dropdown-item', function () {

    $('#CROP_CATEGORY_Button').text($(this)[0].value)
    $("#CROP_CATEGORY_Button").dropdown('toggle');

})


function Get_CROP_CATEGORY() {

    var docRef = firestore.collection("ShetiPik").get().then((querySnapshot) => {
        querySnapshot.forEach((doc) => {
            // doc.data() is never undefined for query doc snapshots

            CROP_CATEGORY_list[CROP_CATEGORY_list_index++] = doc.data().mainCatName;

        });
    }).then(() => {


        buildDropDown_CROP_CATEGORY(CROP_CATEGORY_list);
    }).catch((error) => {
        console.log("Error getting document:", error);
    });

}

Get_CROP_CATEGORY();

function Get_CROP_List(params, flag) {
    var pik_child = document.getElementById("menuItems-pika");

    CROP_LIST = [];
    CROP_LIST_index = 0;

    var docRef = firestore.collection("ShetiPik").where("mainCatName", "==", params).get().then((querySnapshot) => {
        querySnapshot.forEach((doc) => {
            // doc.data() is never undefined for query doc snapshots
            Selected_Main_Category_Doc = doc.id
            //  console.log("Vivek Dhande",  doc.data())

            var docRef = firestore.collection("ShetiPik").doc(doc.id).collection("SubCat")

            docRef.get().then((querySnapshot) => {

                querySnapshot.forEach(element => {

                    CROP_LIST[CROP_LIST_index++] = element.data().pikName;
                    //     console.log("Pika Data",element.data().pikName) 
                });
            }).then(() => {
                while (pik_child.childElementCount !== 0) {
                    pik_child.firstChild.remove();
                }

                buildDropDown_CROP(CROP_LIST);

            }).catch((error) => {
                console.log("Error getting document:", error);
            });


        });
    }).then(() => {

    }).catch((error) => {
        console.log("Error getting document:", error);
    });
}

let search_CROP = document.getElementById("search_CROP_DROPDOWN")

//Find every item inside the dropdown
let Main_CROP = document.getElementById("menuItems-CROP_DROPDOWN");

function buildDropDown_CROP(values) {
    let contents = []
    for (let CROP of values) {
        contents.push(`<input type="button" id="dropdown-menuItems-pika" class="dropdown-item"  type="button" value="${CROP}"/>`)
    }
    $('#menuItems-CROP_DROPDOWN').append(contents.join(""))

    //Hide the row that shows no items were found
    $('#empty').hide()
}



//Capture the event when user types into the search box
search_CROP.addEventListener('input', function () {


    filter_Main_pik(search_CROP.value.trim().toLowerCase())
})

//For every word entered by the user, check if the symbol starts with that word
//If it does show the symbol, else hide it
function filter_Main_pik(word) {
    let length = Main_CROP.children.length
    let collection = []
    let hidden = 0
    for (let i = 0; i < length; i++) {
        if (Main_CROP.children[i].value.toLowerCase().startsWith(word)) {
            $(Main_CROP.children[i]).show()
        }
        else {
            $(Main_CROP.children[i]).hide()
            hidden++
        }
    }

    //If all items are hidden, show the empty view
    if (hidden === length) {
        $('#empty').show()
    }
    else {
        $('#empty').hide()
    }
}

//If the user clicks on any item, set the title of the button as the text of the item
$('#menuItems-CROP_DROPDOWN').on('click', '.dropdown-item', function () {

    CropSelected = "crop";
    Selected_Crop = $(this)[0].value
    $('#CROP_DROPDOWN_Button').text($(this)[0].value)
    $("#CROP_DROPDOWN_Button").dropdown('toggle');


})



function Get_VIBHAG(params) {

    firestore.collection("SaatBara").get().then((querySnapshot) => {
        querySnapshot.forEach((doc) => {
            // doc.data() is never undefined for query doc snapshots


            VIBHAG_List[VIBHAG_List_index++] = doc.data().name;
        });
    }).then(() => {


        buildDropDown_vibhag(VIBHAG_List);
    })

}

Get_VIBHAG();

//Vibhag
// let items = document.getElementsByClassName("dropdown-item")

function buildDropDown_vibhag(values) {
    let contents = []
    for (let vibhaglist of values) {
        contents.push(`<input type="button" class="dropdown-item" type="button" value=${vibhaglist} onclick="Get_DISTRICT(this.value)"/>`)
    }
    $('#menuItems_Vibhag_DROPDOWN').append(contents.join(""))

    //Hide the row that shows no items were found
    $('#empty').hide()
}

//Capture the event when user types into the search box


//For every word entered by the user, check if the symbol starts with that word
//If it does show the symbol, else hide it

//If the user clicks on any item, set the title of the button as the text of the item
$('#menuItems_Vibhag_DROPDOWN').on('click', '.dropdown-item', function () {

    document.querySelector('#District_Dropdown_button').disabled = false
    $('#Vibhag_DROPDOWN_button').text($(this)[0].value)
    $("#Vibhag_DROPDOWN_button").dropdown('toggle');


})


function Get_VIBHAG_E(params) {

    firestore.collection("SaatBara").get().then((querySnapshot) => {
        querySnapshot.forEach((doc) => {
            // doc.data() is never undefined for query doc snapshots


            VIBHAG_List_E[VIBHAG_List_index_E++] = doc.data().name;
        });
    }).then(() => {


        buildDropDown_vibhag_E(VIBHAG_List_E);
    })

}

Get_VIBHAG_E();

//Vibhag
// let items = document.getElementsByClassName("dropdown-item")

function buildDropDown_vibhag_E(values) {
    let contents = []
    for (let vibhaglist of values) {
        contents.push(`<input type="button" class="dropdown-item" type="button" value=${vibhaglist} onclick="Get_DISTRICT_E(this.value)"/>`)
    }
    $('#menuItems_Vibhag_DROPDOWN_E').append(contents.join(""))

    //Hide the row that shows no items were found
    $('#empty').hide()
}

//Capture the event when user types into the search box


//For every word entered by the user, check if the symbol starts with that word
//If it does show the symbol, else hide it

//If the user clicks on any item, set the title of the button as the text of the item
$('#menuItems_Vibhag_DROPDOWN_E').on('click', '.dropdown-item', function () {

    document.querySelector('#District_Dropdown_button_E').disabled = false
    $('#Vibhag_DROPDOWN_button_E').text($(this)[0].value)
    $("#Vibhag_DROPDOWN_button_E").dropdown('toggle');


})




function Get_DISTRICT(params, flag) {


    var Dist_child_ = document.getElementById("menuItems-District_Dropdown");



    firestore.collection("SaatBara").where("name", "==", params).get().then((querySnapshot) => {
        querySnapshot.forEach((doc) => {
            // doc.data() is never undefined for query doc snapshots
            currentVibhag = doc.id;
        });
    }).then(() => {
        var docRef = firestore.collection("SaatBara").doc(currentVibhag).collection("District");
        docRef.get().then((querySnapshot) => {
            querySnapshot.forEach((doc) => {
                // doc.data() is never undefined for query doc snapshots
                DISTRICT_List[DISTRICT_List_index++] = doc.data().name;
            });
        }).then(() => {
            while (Dist_child_.childElementCount !== 0) {

                Dist_child_.firstChild.remove();
            }
            console.log("Tahasil Karyalay", District_List)
            buildDropDown_District(DISTRICT_List);
        }).catch((error) => {
            console.log("Error getting document:", error);
        });

    })

}

let search_District_Dropdown = document.getElementById("search_District_Dropdown")

//Find every item inside the dropdown
let District_Dropdown_items = document.getElementById("menuItems-District_Dropdown");

function buildDropDown_District(values) {


    let contents = []
    for (let district of values) {
        contents.push(`<input type="button" id="dropdown-item-dist" class="dropdown-item"  type="button" value="${district}" onclick="Get_TALUKA(this.value,'District')"/>`)
    }
    $('#menuItems-District_Dropdown').append(contents.join(""))

    //Hide the row that shows no items were found
    $('#empty').hide()
}



//Capture the event when user types into the search box
search_District_Dropdown.addEventListener('input', function () {

    filter_dist_A(search_District_Dropdown.value.trim().toLowerCase())
})

//For every word entered by the user, check if the symbol starts with that word
//If it does show the symbol, else hide it
function filter_dist_A(word) {
    let length = District_Dropdown_items.children.length
    let collection = []
    let hidden = 0
    for (let i = 0; i < length; i++) {
        if (District_Dropdown_items.children[i].value.toLowerCase().startsWith(word)) {
            $(District_Dropdown_items.children[i]).show()
        }
        else {
            $(District_Dropdown_items.children[i]).hide()
            hidden++
        }
    }

    //If all items are hidden, show the empty view
    if (hidden === length) {
        $('#empty').show()
    }
    else {
        $('#empty').hide()
    }
}

//If the user clicks on any item, set the title of the button as the text of the item
$('#menuItems-District_Dropdown').on('click', '.dropdown-item', function () {

    document.querySelector('#Taluka_Dropdown_Button').disabled = false
    $('#District_Dropdown_button').text($(this)[0].value)
    $("#District_Dropdown_button").dropdown('toggle');

})


function Get_DISTRICT_E(params, flag) {


    var Dist_child_ = document.getElementById("menuItems-District_Dropdown_E");



    firestore.collection("SaatBara").where("name", "==", params).get().then((querySnapshot) => {
        querySnapshot.forEach((doc) => {
            // doc.data() is never undefined for query doc snapshots
            currentVibhag = doc.id;
        });
    }).then(() => {
        var docRef = firestore.collection("SaatBara").doc(currentVibhag).collection("District");
        docRef.get().then((querySnapshot) => {
            querySnapshot.forEach((doc) => {
                // doc.data() is never undefined for query doc snapshots
                DISTRICT_List_E[DISTRICT_List_index_E++] = doc.data().name;
            });
        }).then(() => {
            while (Dist_child_.childElementCount !== 0) {

                Dist_child_.firstChild.remove();
            }

            buildDropDown_District_E(DISTRICT_List_E);
        }).catch((error) => {
            console.log("Error getting document:", error);
        });

    })

}

let search_District_Dropdown_E = document.getElementById("search_District_Dropdown_E")

//Find every item inside the dropdown
let District_Dropdown_items_E = document.getElementById("menuItems-District_Dropdown_E");

function buildDropDown_District_E(values) {


    let contents = []
    for (let district of values) {
        contents.push(`<input type="button" id="dropdown-item-dist" class="dropdown-item"  type="button" value="${district}" onclick="Get_TALUKA_E(this.value,'District')"/>`)
    }
    $('#menuItems-District_Dropdown_E').append(contents.join(""))

    //Hide the row that shows no items were found
    $('#empty').hide()
}

//Capture the event when user types into the search box
search_District_Dropdown_E.addEventListener('input', function () {

    filter_dist_E(search_District_Dropdown_E.value.trim().toLowerCase())
})

//For every word entered by the user, check if the symbol starts with that word
//If it does show the symbol, else hide it
function filter_dist_E(word) {
    let length = District_Dropdown_items_E.children.length
    let collection = []
    let hidden = 0
    for (let i = 0; i < length; i++) {
        if (District_Dropdown_items_E.children[i].value.toLowerCase().startsWith(word)) {
            $(District_Dropdown_items_E.children[i]).show()
        }
        else {
            $(District_Dropdown_items_E.children[i]).hide()
            hidden++
        }
    }

    //If all items are hidden, show the empty view
    if (hidden === length) {
        $('#empty').show()
    }
    else {
        $('#empty').hide()
    }
}


//If the user clicks on any item, set the title of the button as the text of the item
$('#menuItems-District_Dropdown_E').on('click', '.dropdown-item', function () {

    document.querySelector('#Taluka_Dropdown_Button_E').disabled = false
    $('#District_Dropdown_button_E').text($(this)[0].value)
    $("#District_Dropdown_button_E").dropdown('toggle');

})



function Get_TALUKA(params, flag) {

    var Talu_child = document.getElementById("menuItems-Taluka_Dropdown");

    TALUKA_List = [];
    TALUKA_List_index = 0;


    CurrentSelectedFilter = flag;

    firestore.collection("SaatBara").doc(currentVibhag).collection("District").where("name", "==", params).get().then((querySnapshot) => {
        querySnapshot.forEach((doc) => {
            // doc.data() is never undefined for query doc snapshots

            currentDistrict = doc.id;
        });
    }).then(() => {

        var docRef = firestore.collection("SaatBara").doc(currentVibhag).collection("District").doc(currentDistrict).collection("Talukas")

        docRef.get().then((querySnapshot) => {
            querySnapshot.forEach((doc) => {
                // doc.data() is never undefined for query doc snapshots

                TALUKA_List[TALUKA_List_index++] = doc.data().dtname;

            });
        }).then(() => {

            while (Talu_child.childElementCount !== 0) {

                Talu_child.firstChild.remove();

            }
            buildDropDown_Taluka(TALUKA_List);
        }).catch((error) => {
            console.log("Error getting document:", error);
        });
    })

}



let search_Taluka_Dropdown = document.getElementById("search_Taluka_Dropdown")

//Find every item inside the dropdown
let Taluka_Dropdown_items = document.getElementById("menuItems-Taluka_Dropdown");

function buildDropDown_Taluka(values) {
    let contents = []
    for (let Taluka of values) {
        contents.push(`<input type="button" id="dropdown-item-taha" class="dropdown-item"  type="button" value="${Taluka}" onclick="Get_VILLAGE(this.value,'Tahasil')"/>`)
    }
    $('#menuItems-Taluka_Dropdown').append(contents.join(""))

    //Hide the row that shows no items were found
    $('#empty').hide()
}

search_Taluka_Dropdown.addEventListener('input', function () {


    filter_taha_A(search_Taluka_Dropdown.value.trim().toLowerCase())
})

function filter_taha_A(word) {
    let length = Taluka_Dropdown_items.children.length
    let collection = []
    let hidden = 0
    for (let i = 0; i < length; i++) {
        if (Taluka_Dropdown_items.children[i].value.toLowerCase().startsWith(word)) {
            $(Taluka_Dropdown_items.children[i]).show()
        }
        else {
            $(Taluka_Dropdown_items.children[i]).hide()
            hidden++
        }
    }

    //If all items are hidden, show the empty view
    if (hidden === length) {
        $('#empty').show()
    }
    else {
        $('#empty').hide()
    }
}

//If the user clicks on any item, set the title of the button as the text of the item
$('#menuItems-Taluka_Dropdown').on('click', '.dropdown-item', function () {

    document.querySelector('#village_Dropdown_button').disabled = false

    $('#Taluka_Dropdown_Button').text($(this)[0].value)
    $("#Taluka_Dropdown_Button").dropdown('toggle');

})




function Get_TALUKA_E(params, flag) {

    var Talu_child = document.getElementById("menuItems-Taluka_Dropdown_E");

    TALUKA_List_E = [];
    TALUKA_List_index_E = 0;


    CurrentSelectedFilter = flag;

    firestore.collection("SaatBara").doc(currentVibhag).collection("District").where("name", "==", params).get().then((querySnapshot) => {
        querySnapshot.forEach((doc) => {
            // doc.data() is never undefined for query doc snapshots

            currentDistrict = doc.id;
        });
    }).then(() => {

        var docRef = firestore.collection("SaatBara").doc(currentVibhag).collection("District").doc(currentDistrict).collection("Talukas")

        docRef.get().then((querySnapshot) => {
            querySnapshot.forEach((doc) => {
                // doc.data() is never undefined for query doc snapshots

                TALUKA_List_E[TALUKA_List_index_E++] = doc.data().dtname;

            });
        }).then(() => {

            while (Talu_child.childElementCount !== 0) {

                Talu_child.firstChild.remove();

            }
            buildDropDown_Taluka_E(TALUKA_List_E);
        }).catch((error) => {
            console.log("Error getting document:", error);
        });
    })

}



let search_Taluka_Dropdown_E = document.getElementById("search_Taluka_Dropdown_E")

//Find every item inside the dropdown
let Taluka_Dropdown_items_E = document.getElementById("menuItems-Taluka_Dropdown_E");

function buildDropDown_Taluka_E(values) {
    let contents = []
    for (let Taluka of values) {
        contents.push(`<input type="button" id="dropdown-item-taha" class="dropdown-item"  type="button" value="${Taluka}" onclick="Get_VILLAGE_E(this.value,'Tahasil')"/>`)
    }
    $('#menuItems-Taluka_Dropdown_E').append(contents.join(""))

    //Hide the row that shows no items were found
    $('#empty').hide()
}

search_Taluka_Dropdown_E.addEventListener('input', function () {


    filter_taha_E(search_Taluka_Dropdown_E.value.trim().toLowerCase())
})

function filter_taha_E(word) {
    let length = Taluka_Dropdown_items_E.children.length
    let collection = []
    let hidden = 0
    for (let i = 0; i < length; i++) {
        if (Taluka_Dropdown_items_E.children[i].value.toLowerCase().startsWith(word)) {
            $(Taluka_Dropdown_items_E.children[i]).show()
        }
        else {
            $(Taluka_Dropdown_items_E.children[i]).hide()
            hidden++
        }
    }

    //If all items are hidden, show the empty view
    if (hidden === length) {
        $('#empty').show()
    }
    else {
        $('#empty').hide()
    }
}

//If the user clicks on any item, set the title of the button as the text of the item
$('#menuItems-Taluka_Dropdown_E').on('click', '.dropdown-item', function () {

    document.querySelector('#village_Dropdown_button_E').disabled = false

    $('#Taluka_Dropdown_Button_E').text($(this)[0].value)
    $("#Taluka_Dropdown_Button_E").dropdown('toggle');

})


function Get_VILLAGE(params, flag) {
    var Village_child = document.getElementById("menuItems-village_Dropdown");

    VILLAGE_List = [];
    VILLAGE_List_index = 0;
    CurrentSelectedFilter = flag;

    firestore.collection("SaatBara").doc(currentVibhag).collection("District").doc(currentDistrict).collection("Talukas").where("dtname", "==", params).get().then((querySnapshot) => {
        querySnapshot.forEach((doc) => {
            // doc.data() is never undefined for query doc snapshots

            currentTaluka = doc.id
        });
    }).then(() => {

        var docRef = firestore.collection("SaatBara").doc(currentVibhag).collection("District").doc(currentDistrict).collection("Talukas").doc(currentTaluka).collection("Villages")

        docRef.get().then((querySnapshot) => {
            querySnapshot.forEach((doc) => {
                // doc.data() is never undefined for query doc snapshots

                VILLAGE_List[VILLAGE_List_index++] = doc.data().village_name;


            });
        }).then(() => {
            console.log("Village Karyalay", Village_List)
            while (Village_child.childElementCount !== 0) {

                Village_child.firstChild.remove();
            }
            buildDropDown_VILLAGE(VILLAGE_List);
        }).catch((error) => {
            console.log("Error getting document:", error);
        });
    })

}

let Search_VILLAGE = document.getElementById("search_VILLAGE")

//Find every item inside the dropdown
let village_items_village_Dropdown = document.getElementById("menuItems-village_Dropdown");

function buildDropDown_VILLAGE(values) {
    let contents = []
    for (let VILLAGE of values) {
        contents.push(`<input type="button" id="dropdown-item-village" class="dropdown-item"  type="button" value="${VILLAGE}"  />`)
    }
    $('#menuItems-village_Dropdown').append(contents.join(""))

    //Hide the row that shows no items were found
    $('#empty').hide()
}



//Capture the event when user types into the search box
Search_VILLAGE.addEventListener('input', function () {


    filter_villa_A(Search_VILLAGE.value.trim().toLowerCase())
})

//For every word entered by the user, check if the symbol starts with that word
//If it does show the symbol, else hide it
function filter_villa_A(word) {
    let length = village_items_village_Dropdown.children.length
    let collection = []
    let hidden = 0
    for (let i = 0; i < length; i++) {
        if (village_items_village_Dropdown.children[i].value.toLowerCase().startsWith(word)) {
            $(village_items_village_Dropdown.children[i]).show()
        }
        else {
            $(village_items_village_Dropdown.children[i]).hide()
            hidden++
        }
    }

    //If all items are hidden, show the empty view
    if (hidden === length) {
        $('#empty').show()
    }
    else {
        $('#empty').hide()
    }
}

//If the user clicks on any item, set the title of the button as the text of the item
$('#menuItems-village_Dropdown').on('click', '.dropdown-item', function () {

    $('#village_Dropdown_button').text($(this)[0].value)
    $("#village_Dropdown_button").dropdown('toggle');

})


function Get_VILLAGE_E(params, flag) {

    var Village_child = document.getElementById("menuItems-village_Dropdown_E");

    VILLAGE_List_E = [];
    VILLAGE_List_index_E = 0;
    CurrentSelectedFilter = flag;

    firestore.collection("SaatBara").doc(currentVibhag).collection("District").doc(currentDistrict).collection("Talukas").where("dtname", "==", params).get().then((querySnapshot) => {
        querySnapshot.forEach((doc) => {
            // doc.data() is never undefined for query doc snapshots

            currentTaluka = doc.id
        });
    }).then(() => {

        var docRef = firestore.collection("SaatBara").doc(currentVibhag).collection("District").doc(currentDistrict).collection("Talukas").doc(currentTaluka).collection("Villages")

        docRef.get().then((querySnapshot) => {
            querySnapshot.forEach((doc) => {
                // doc.data() is never undefined for query doc snapshots

                VILLAGE_List_E[VILLAGE_List_index_E++] = doc.data().village_name;

            });
        }).then(() => {
            console.log("Village Karyalay", Village_List)
            while (Village_child.childElementCount !== 0) {

                Village_child.firstChild.remove();
            }
            buildDropDown_VILLAGE_E(VILLAGE_List_E);
        }).catch((error) => {
            console.log("Error getting document:", error);
        });
    })

}

let Search_VILLAGE_E = document.getElementById("search_VILLAGE_E")

let village_items_village_Dropdown_E = document.getElementById("menuItems-village_Dropdown_E");

function buildDropDown_VILLAGE_E(values) {
    let contents = []
    for (let VILLAGE of values) {
        contents.push(`<input type="button" id="dropdown-item-village" class="dropdown-item"  type="button" value="${VILLAGE}"  />`)
    }
    $('#menuItems-village_Dropdown_E').append(contents.join(""))

    //Hide the row that shows no items were found
    $('#empty').hide()
}



//Capture the event when user types into the search box
Search_VILLAGE_E.addEventListener('input', function () {


    filter_villa_E(Search_VILLAGE_E.value.trim().toLowerCase())
})

//For every word entered by the user, check if the symbol starts with that word
//If it does show the symbol, else hide it
function filter_villa_E(word) {
    let length = village_items_village_Dropdown_E.children.length
    let collection = []
    let hidden = 0
    for (let i = 0; i < length; i++) {
        if (village_items_village_Dropdown_E.children[i].value.toLowerCase().startsWith(word)) {
            $(village_items_village_Dropdown_E.children[i]).show()
        }
        else {
            $(village_items_village_Dropdown_E.children[i]).hide()
            hidden++
        }
    }

    //If all items are hidden, show the empty view
    if (hidden === length) {
        $('#empty').show()
    }
    else {
        $('#empty').hide()
    }
}

//If the user clicks on any item, set the title of the button as the text of the item
$('#menuItems-village_Dropdown_E').on('click', '.dropdown-item', function () {

    $('#village_Dropdown_button_E').text($(this)[0].value)
    $("#village_Dropdown_button_E").dropdown('toggle');

})






var CropCategory_list = [];
var CropCategory_list_index = 0;

var pika_list = [];
var pika_list_index = 0;

var Vibhag_List = [];
var Vibhag_List_index = 0;

let District_List = [];
let District_List_index = 0;

let Tahasil_List = [];
let Tahasil_List_index = 0;

let Village_List = [];
let Village_List_index = 0;

function Get_Main_Category() {

    var docRef = firestore.collection("ShetiPik").get().then((querySnapshot) => {
        querySnapshot.forEach((doc) => {
            // doc.data() is never undefined for query doc snapshots

            CropCategory_list[CropCategory_list_index++] = doc.data().mainCatName;

        });
    }).then(() => {


        buildDropDown_Main_cat(CropCategory_list);
    }).catch((error) => {
        console.log("Error getting document:", error);
    });

}

Get_Main_Category();


let search_pika = document.getElementById("searchCoin5")

//Find every item inside the dropdown
let Main_pika_items = document.getElementById("menuItems-pika");

function buildDropDown_pika(values) {
    let contents = []
    for (let pika of values) {
        contents.push(`<input type="button" id="dropdown-menuItems-pika" class="dropdown-item"  type="button" value="${pika}"/>`)
    }
    $('#menuItems-pika').append(contents.join(""))

    //Hide the row that shows no items were found
    $('#empty').hide()
}



//Capture the event when user types into the search box
search_pika.addEventListener('input', function () {


    filter_Main_pik(search_pika.value.trim().toLowerCase())
})

//For every word entered by the user, check if the symbol starts with that word
//If it does show the symbol, else hide it
function filter_Main_pik(word) {
    let length = Main_pika_items.children.length
    let collection = []
    let hidden = 0
    for (let i = 0; i < length; i++) {
        if (Main_pika_items.children[i].value.toLowerCase().startsWith(word)) {
            $(Main_pika_items.children[i]).show()
        }
        else {
            $(Main_pika_items.children[i]).hide()
            hidden++
        }
    }

    //If all items are hidden, show the empty view
    if (hidden === length) {
        $('#empty').show()
    }
    else {
        $('#empty').hide()
    }
}

//If the user clicks on any item, set the title of the button as the text of the item
$('#menuItems-pika').on('click', '.dropdown-item', function () {

    CropSelected = "crop";
    Selected_Crop = $(this)[0].value
    $('#User_Peka_Sub_filter').text($(this)[0].value)
    $("#User_Peka_Sub_filter").dropdown('toggle');


})



function Get_Pika_Sub_Category(params, flag) {
    getpika(params);
}

function getpika(params) {

    var pik_child = document.getElementById("menuItems-pika");

    pika_list = [];
    pika_list_index = 0;

    var docRef = firestore.collection("ShetiPik").where("mainCatName", "==", params).get().then((querySnapshot) => {
        querySnapshot.forEach((doc) => {
            // doc.data() is never undefined for query doc snapshots
            Selected_Main_Category_Doc = doc.id
            //  console.log("Vivek Dhande",  doc.data())

            var docRef = firestore.collection("ShetiPik").doc(doc.id).collection("SubCat")

            docRef.get().then((querySnapshot) => {

                querySnapshot.forEach(element => {

                    pika_list[pika_list_index++] = element.data().pikName;
                    //     console.log("Pika Data",element.data().pikName) 
                });
            }).then(() => {
                while (pik_child.childElementCount !== 0) {
                    pik_child.firstChild.remove();
                }
                console.log("Pika Data", pika_list);
                buildDropDown_pika(pika_list);

            }).catch((error) => {
                console.log("Error getting document:", error);
            });


        });
    }).then(() => {





    }).catch((error) => {
        console.log("Error getting document:", error);
    });

}

function Get_Vibhag(params) {

    firestore.collection("SaatBara").get().then((querySnapshot) => {
        querySnapshot.forEach((doc) => {
            // doc.data() is never undefined for query doc snapshots


            Vibhag_List[Vibhag_List_index++] = doc.data().name;
        });
    }).then(() => {


        buildDropDown(Vibhag_List);
    })

}

Get_Vibhag();

//Vibhag
let items = document.getElementsByClassName("dropdown-item")
function buildDropDown(values) {
    let contents = []
    for (let name of values) {
        contents.push(`<input type="button" class="dropdown-item" type="button" value=${name} onclick="Get_District(this.value)"/>`)
    }
    $('#menuItems').append(contents.join(""))

    //Hide the row that shows no items were found
    $('#empty').hide()
}

//Capture the event when user types into the search box


//For every word entered by the user, check if the symbol starts with that word
//If it does show the symbol, else hide it

//If the user clicks on any item, set the title of the button as the text of the item
$('#menuItems').on('click', '.dropdown-item', function () {

    document.querySelector('#District_Drop_Down').disabled = false
    $('#dropdown_coins').text($(this)[0].value)
    $("#dropdown_coins").dropdown('toggle');


})


function Get_District(params, flag) {

    District_List = [];
    District_List_index = 0;
    var Dist_child = document.getElementById("menuItems-dist");

    console.log("menuItems-dist", Dist_child.childElementCount)

    firestore.collection("SaatBara").where("name", "==", params).get().then((querySnapshot) => {
        querySnapshot.forEach((doc) => {
            // doc.data() is never undefined for query doc snapshots
            currentVibhag = doc.id;
        });
    }).then(() => {
        var docRef = firestore.collection("SaatBara").doc(currentVibhag).collection("District");
        docRef.get().then((querySnapshot) => {
            querySnapshot.forEach((doc) => {
                // doc.data() is never undefined for query doc snapshots
                District_List[District_List_index++] = doc.data().name;
            });
        }).then(() => {
            while (Dist_child.childElementCount !== 0) {

                Dist_child.firstChild.remove();
            }
            console.log("Tahasil Karyalay", District_List)
            buildDropDown_dist(District_List);
        }).catch((error) => {
            console.log("Error getting document:", error);
        });

    })

}

let search_Dist = document.getElementById("searchCoin1")

//Find every item inside the dropdown
let Dist_items = document.getElementById("menuItems-dist");

function buildDropDown_dist(values) {


    let contents = []
    for (let dist of values) {
        contents.push(`<input type="button" id="dropdown-item-dist" class="dropdown-item"  type="button" value="${dist}" onclick="Get_Taluka(this.value,'District')"/>`)
    }
    $('#menuItems-dist').append(contents.join(""))

    //Hide the row that shows no items were found
    $('#empty').hide()
}


function filter(word) {
    let length = items.length
    let collection = []
    let hidden = 0
    console.log(Dist_items.children[0])
    for (let i = 0; i < length; i++) {
        if (items[i].value.toLowerCase().startsWith(word)) {
            $(items[i]).show()
        }
        else {
            $(items[i]).hide()
            hidden++
        }
    }

    //If all items are hidden, show the empty view
    if (hidden === length) {
        $('#empty').show()
    }
    else {
        $('#empty').hide()
    }
}

//Capture the event when user types into the search box
search_Dist.addEventListener('input', function () {

    filter_dist(search_Dist.value.trim().toLowerCase())
})

//For every word entered by the user, check if the symbol starts with that word
//If it does show the symbol, else hide it
function filter_dist(word) {
    let length = Dist_items.children.length
    let collection = []
    let hidden = 0
    for (let i = 0; i < length; i++) {
        if (Dist_items.children[i].value.toLowerCase().startsWith(word)) {
            $(Dist_items.children[i]).show()
        }
        else {
            $(Dist_items.children[i]).hide()
            hidden++
        }
    }

    //If all items are hidden, show the empty view
    if (hidden === length) {
        $('#empty').show()
    }
    else {
        $('#empty').hide()
    }
}

//If the user clicks on any item, set the title of the button as the text of the item
$('#menuItems-dist').on('click', '.dropdown-item', function () {

    document.querySelector('#Tahasil').disabled = false
    $('#District_Drop_Down').text($(this)[0].value)
    $("#District_Drop_Down").dropdown('toggle');



})

function Get_Taluka(params, flag) {
    var Talu_child = document.getElementById("menuItems-Taluka");

    Tahasil_List = [];
    Tahasil_List_index = 0;


    CurrentSelectedFilter = flag;

    firestore.collection("SaatBara").doc(currentVibhag).collection("District").where("name", "==", params).get().then((querySnapshot) => {
        querySnapshot.forEach((doc) => {
            // doc.data() is never undefined for query doc snapshots

            currentDistrict = doc.id;
        });
    }).then(() => {

        var docRef = firestore.collection("SaatBara").doc(currentVibhag).collection("District").doc(currentDistrict).collection("Talukas")

        docRef.get().then((querySnapshot) => {
            querySnapshot.forEach((doc) => {
                // doc.data() is never undefined for query doc snapshots
                console.log()
                Tahasil_List[Tahasil_List_index++] = doc.data().dtname;


            });
        }).then(() => {
            console.log("Tahasil Karyalay", Tahasil_List)
            while (Talu_child.childElementCount !== 0) {

                Talu_child.firstChild.remove();
            }
            buildDropDown_tahasil(Tahasil_List);
        }).catch((error) => {
            console.log("Error getting document:", error);
        });
    })

}

let search_Taluka = document.getElementById("searchCoin2")

//Find every item inside the dropdown
let Taluka_items = document.getElementById("menuItems-Taluka");

function buildDropDown_tahasil(values) {
    let contents = []
    for (let taluka of values) {
        contents.push(`<input type="button" id="dropdown-item-taha" class="dropdown-item"  type="button" value="${taluka}" onclick="Get_village(this.value,'Tahasil')"/>`)
    }
    $('#menuItems-Taluka').append(contents.join(""))

    //Hide the row that shows no items were found
    $('#empty').hide()
}



search_Taluka.addEventListener('input', function () {


    filter_taha(search_Taluka.value.trim().toLowerCase())
})


function filter_taha(word) {
    let length = Taluka_items.children.length
    let collection = []
    let hidden = 0
    for (let i = 0; i < length; i++) {
        if (Taluka_items.children[i].value.toLowerCase().startsWith(word)) {
            $(Taluka_items.children[i]).show()
        }
        else {
            $(Taluka_items.children[i]).hide()
            hidden++
        }
    }

    //If all items are hidden, show the empty view
    if (hidden === length) {
        $('#empty').show()
    }
    else {
        $('#empty').hide()
    }
}

//If the user clicks on any item, set the title of the button as the text of the item
$('#menuItems-Taluka').on('click', '.dropdown-item', function () {


    document.querySelector('#village').disabled = false

    $('#Tahasil').text($(this)[0].value)
    $("#Tahasil").dropdown('toggle');

})

function Get_village(params, flag) {
    var Village_child = document.getElementById("menuItems-village");
    Village_List = [];
    Village_List_index = 0;
    CurrentSelectedFilter = flag;

    firestore.collection("SaatBara").doc(currentVibhag).collection("District").doc(currentDistrict).collection("Talukas").where("dtname", "==", params).get().then((querySnapshot) => {
        querySnapshot.forEach((doc) => {
            // doc.data() is never undefined for query doc snapshots

            currentTaluka = doc.id
        });
    }).then(() => {

        var docRef = firestore.collection("SaatBara").doc(currentVibhag).collection("District").doc(currentDistrict).collection("Talukas").doc(currentTaluka).collection("Villages")

        docRef.get().then((querySnapshot) => {
            querySnapshot.forEach((doc) => {
                // doc.data() is never undefined for query doc snapshots

                Village_List[Village_List_index++] = doc.data().village_name;


            });
        }).then(() => {
            console.log("Village Karyalay", Village_List)
            while (Village_child.childElementCount !== 0) {

                Village_child.firstChild.remove();
            }
            buildDropDown_village(Village_List);
        }).catch((error) => {
            console.log("Error getting document:", error);
        });
    })

}


let search_village = document.getElementById("searchCoin3")

//Find every item inside the dropdown
let village_items = document.getElementById("menuItems-village");

function buildDropDown_village(values) {
    let contents = []
    for (let village of values) {
        contents.push(`<input type="button" id="dropdown-item-village" class="dropdown-item"  type="button" value="${village}"  />`)
    }
    $('#menuItems-village').append(contents.join(""))

    //Hide the row that shows no items were found
    $('#empty').hide()
}



//Capture the event when user types into the search box
search_village.addEventListener('input', function () {


    filter_villa(search_village.value.trim().toLowerCase())
})

//For every word entered by the user, check if the symbol starts with that word
//If it does show the symbol, else hide it
function filter_villa(word) {
    let length = village_items.children.length
    let collection = []
    let hidden = 0
    for (let i = 0; i < length; i++) {
        if (village_items.children[i].value.toLowerCase().startsWith(word)) {
            $(village_items.children[i]).show()
        }
        else {
            $(village_items.children[i]).hide()
            hidden++
        }
    }

    //If all items are hidden, show the empty view
    if (hidden === length) {
        $('#empty').show()
    }
    else {
        $('#empty').hide()
    }
}

//If the user clicks on any item, set the title of the button as the text of the item
$('#menuItems-village').on('click', '.dropdown-item', function () {

    $('#village').text($(this)[0].value)
    $("#village").dropdown('toggle');

})






function clickToChangeUpload(id) {
    console.log(id)
    if (id === 'Videos') {
        document.getElementById('ImagesInputField').classList.remove('btn-dark');
        document.getElementById('ImagesInputField').classList.add('btn-white');
        document.getElementById('VideosInputField').classList.add('btn-dark');
        document.getElementById('VideosInputField').classList.remove('btn-white');
    } else {
        document.getElementById('ImagesInputField').classList.add('btn-dark');
        document.getElementById('ImagesInputField').classList.remove('btn-white');
        document.getElementById('VideosInputField').classList.add('btn-white');
        document.getElementById('VideosInputField').classList.remove('btn-dark');
    }
}
function clickToChangeUploadUPD(id) {
    console.log(id)
    if (id === 'Videos') {
        document.getElementById('ImagesInputFieldUPD').classList.remove('btn-dark');
        document.getElementById('ImagesInputFieldUPD').classList.add('btn-white');
        document.getElementById('VideosInputFieldUPD').classList.add('btn-dark');
        document.getElementById('VideosInputFieldUPD').classList.remove('btn-white');
    } else {
        document.getElementById('ImagesInputFieldUPD').classList.add('btn-dark');
        document.getElementById('ImagesInputFieldUPD').classList.remove('btn-white');
        document.getElementById('VideosInputFieldUPD').classList.add('btn-white');
        document.getElementById('VideosInputFieldUPD').classList.remove('btn-dark');
    }
}


var UplaodedImageURLBanner = '';
var UplaodedImageURL = '';
var UplaodedLogoURL = '';
var UplaodedVideoURL = '';
var ArrayOfProducts = [];
var Array_BannerOne = [];
var DistrictsARRAY = [];

function ClickToUplaodFiles(value, NAME) {
    if (value === 'uploadImageLogo') {
        const ref = firebase.storage().ref();
        const fileInput = document.getElementById("uploadImageLogo");
        const file = fileInput.files[0];
        if (file) {
            const contentType = file.type;
            document.getElementById('previewImgLOGO').src = 'https://i.gifer.com/origin/34/34338d26023e5515f6cc8969aa027bca.gif';
            if (contentType.startsWith("image/")) {
                const name = file.name;
                const metadata = {
                    contentType: contentType
                };

                const task = ref.child(`${NAME}/` + name).put(file, metadata);

                task
                    .then(snapshot => snapshot.ref.getDownloadURL())
                    .then((url) => {
                        UplaodedLogoURL = url;
                        console.log(UplaodedLogoURL);
                        document.getElementById('previewImgLOGO').src = url;
                    })
                    .catch((error) => {
                        swal(error.message);
                    });
            } else {
                swal("Please upload a valid image or video file");
            }
        } else {
            swal("Please upload a Logo file");
        }
    } else if (NAME === 'imagesinputField') {
        const ref = firebase.storage().ref();
        const fileInput = document.getElementById("imagesinputField");
        const file = fileInput.files[0];
        if (file) {
            const contentType = file.type;
            document.getElementById(value).innerHTML = '<i class="fa-solid fa-circle-notch fa-spin fa-lg"></i> Uploading';
            if (contentType.startsWith("image/")) {
                const name = file.name;
                const metadata = {
                    contentType: contentType
                };

                const task = ref.child(`IMAGES/` + name).put(file, metadata);

                task
                    .then(snapshot => snapshot.ref.getDownloadURL())
                    .then((url) => {
                        UplaodedImageURL = url;
                        console.log(UplaodedImageURL);
                        document.getElementById('ImagesPreviews').innerHTML = `<img src="${url}" style="width:150px; height:150px; object-fit:contain;" alt="PreviewIamge" />`;
                        document.getElementById(value).innerHTML = '<i class="fa-solid fa-upload"></i> Uplaod';
                    })
                    .catch((error) => {
                        swal(error.message);
                    });
            } else {
                swal("Please upload a valid image or video file");
            }
        } else {
            document.getElementById(value).innerHTML = '<i class="fa-solid fa-upload"></i> Uplaod';
            swal("Please upload a Image file");
        }
    } else if (NAME === 'videosinputField') {
        const ref = firebase.storage().ref();
        const fileInput = document.getElementById("videosinputField");
        const file = fileInput.files[0];
        if (file) {
            const contentType = file.type;
            document.getElementById(value).innerHTML = '<i class="fa-solid fa-circle-notch fa-spin fa-lg"></i> Uploading';
            if (contentType.startsWith("video/")) {
                const name = file.name;
                const metadata = {
                    contentType: contentType
                };

                const task = ref.child(`VIDEOS/` + name).put(file, metadata);

                task
                    .then(snapshot => snapshot.ref.getDownloadURL())
                    .then((url) => {
                        UplaodedVideoURL = url;
                        document.getElementById('VideosPreviews').innerHTML = `<iframe src="${url}" style="width: 100%; height: 250px;" frameborder="0"></iframe>`;
                        console.log(UplaodedVideoURL)
                        document.getElementById(value).innerHTML = 'Uplaod'
                    })
                    .catch((error) => {
                        swal(error.message);
                    });
            } else {
                swal("Please upload a valid image or video file");
                document.getElementById(value).innerHTML = 'Uplaod'
            }
        } else {
            swal("Please upload a Video file");
        }
    } else if (value === 'uploadImageProduct') {
        const ref = firebase.storage().ref();
        const fileInput = document.getElementById("uploadImageProduct");
        const files = fileInput.files;

        if (files.length > 0) {
            // Array to store uploaded URLs
            const uploadedURLs = [];

            const uploadFile = (index) => {
                if (index < files.length) {
                    const file = files[index];

                    document.getElementById('previewImgPRODUCT').src = 'https://media3.giphy.com/media/NgEAblIYpqSlwpj15O/giphy.gif?cid=6c09b952zbqcynkyb8npq8cusnnsa5nr3e6e4ydfhhes2km2&ep=v1_stickers_related&rid=giphy.gif&ct=s';

                    const contentType = file.type;
                    if (contentType.startsWith("image/")) {
                        const name = file.name;
                        const metadata = {
                            contentType: contentType
                        };

                        const task = ref.child(`${NAME}/` + name).put(file, metadata);

                        task
                            .then(snapshot => snapshot.ref.getDownloadURL())
                            .then((url) => {
                                uploadedURLs.push(url);
                                ArrayOfProducts.push(url);

                                if (index === files.length - 1) {
                                    // Last file uploaded, trigger further actions
                                    document.getElementById('previewImgPRODUCT').src = 'https://cdn-icons-png.flaticon.com/512/126/126477.png';
                                    console.log("All files uploaded:", uploadedURLs);
                                }
                                uploadFile(index + 1);
                            }).then(() => {
                                $("#ProductImagePreviews").html('');
                                const renderImages = ArrayOfProducts.map((image, index) => {
                                    return `
                                        <div class="filterItem" style="display: inline-block; margin-right: 10px;">
                                            <div style="position: relative;text-align: end;">
                                                <button type="button" class="btn btn-close btn-sm bg-transparent"  onclick="clickToRemoveImages(${index})">
                                                    <i class="fa-solid fa-xmark text-center p-1 text-danger"></i>
                                                </button>
                                            </div>
                                            <img src="${image}"
                                                alt="profile"
                                                style="border-radius: 10px; width: 100px; height: 100px; object-fit: cover;"
                                                class="img-fluid" />
                                        </div>
                                        `;
                                }).join(' ');
                                $("#ProductImagePreviews").append(`
                                    ${renderImages}
                                `);

                            })
                            .catch((error) => {
                                swal(error.message);
                            });
                    } else {
                        swal("Please upload valid image or video files");
                    }
                }
            };

            // Start uploading files
            uploadFile(0);
        } else {
            swal("Please upload valid image or video files");
        }
    } else if (NAME === 'bannerOne') {
        const ref = firebase.storage().ref();
        const fileInput = document.getElementById("bannerOne");
        const files = fileInput.files;

        if (files.length > 0) {
            // Array to store uploaded URLs
            const uploadedURLs = [];

            const uploadFile = (index) => {
                if (index < files.length) {
                    const file = files[index];
                    const contentType = file.type;
                    if (contentType.startsWith("image/")) {
                        const name = file.name;
                        const metadata = {
                            contentType: contentType
                        };
                        document.getElementById(value).innerHTML = '<i class="fa-solid fa-circle-notch fa-spin fa-lg"></i> Uploading';

                        const task = ref.child(`BANNERS/` + name).put(file, metadata);

                        task
                            .then(snapshot => snapshot.ref.getDownloadURL())
                            .then((url) => {
                                uploadedURLs.push(url);
                                Array_BannerOne.push(url);

                                if (index === files.length - 1) {

                                    console.log("All files uploaded:", uploadedURLs);
                                }
                                uploadFile(index + 1);
                            }).then(() => {
                                document.getElementById(value).innerHTML = '<i class="fa-solid fa-upload"></i> Upload';
                                $("#ImagesBanner1Previews").html('');
                                const renderImages = Array_BannerOne.map((image, index) => {
                                    return `
                                        <div class="filterItem" style="display: inline-block; margin-right: 10px;">
                                            <div style="position: relative;text-align: end;">
                                                <button type="button" class="btn btn-close btn-sm bg-transparent"  onclick="clickToRemoveImagesBanner(${index})">
                                                    <i class="fa-solid fa-xmark text-center p-1 text-danger"></i>
                                                </button>
                                            </div>
                                            <img src="${image}"
                                                alt="profile"
                                                style="border-radius: 10px; width: 100px; height: 100px; object-fit: cover;"
                                                class="img-fluid" />
                                        </div>
                                        `;
                                }).join(' ');
                                $("#ImagesBanner1Previews").append(`
                                    ${renderImages}
                                `);

                            })
                            .catch((error) => {
                                document.getElementById(value).innerHTML = '<i class="fa-solid fa-upload"></i> Upload';
                                swal(error.message);
                            });
                    } else {
                        document.getElementById(value).innerHTML = 'Upload';
                        swal("Please upload valid image or video files");
                    }
                }
            };

            // Start uploading files
            uploadFile(0);
        } else {
            swal("Please upload valid image or video files");
        }
    } else if (NAME === 'bannerTwo') {
        const ref = firebase.storage().ref();
        const fileInput = document.getElementById("bannerTwo");
        const file = fileInput.files[0];
        if (file) {
            const contentType = file.type;
            if (contentType.startsWith("image/")) {
                const name = file.name;
                const metadata = {
                    contentType: contentType
                };

                document.getElementById(value).innerHTML = '<i class="fa-solid fa-circle-notch fa-spin fa-lg"></i> Uploading';
                const task = ref.child(`IMAGES/` + name).put(file, metadata);

                task
                    .then(snapshot => snapshot.ref.getDownloadURL())
                    .then((url) => {
                        UplaodedImageURLBanner = url;
                        console.log(UplaodedImageURL);
                        document.getElementById('ImagesBanner2Previews').innerHTML = `<img src="${url}" style="width:150px; height:150px; object-fit:contain;" alt="PreviewIamge" />`;
                        document.getElementById(value).innerHTML = '<i class="fa-solid fa-upload"></i> Uplaod';
                    })
                    .catch((error) => {
                        document.getElementById(value).innerHTML = '<i class="fa-solid fa-upload"></i> Uplaod'
                        swal(error.message);
                    });
            } else {
                swal("Please upload a valid image or video file");
            }
        } else {
            document.getElementById(value).innerHTML = '<i class="fa-solid fa-upload"></i> Uplaod'
            swal("Please upload a Image file");
        }
    }

}

function clickToRemoveImagesBanner(index) {
    Array_BannerOne.splice(index, 1)
    $("#ImagesBanner1Previews").html('');
    const renderImages = Array_BannerOne.map((image, index) => {
        return `
            <div class="filterItem" style="display: inline-block; margin-right: 10px;">
                <div style="position: relative;text-align: end;">
                    <button type="button" class="btn btn-close btn-sm bg-transparent"  onclick="clickToRemoveImagesBanner(${index})">
                        <i class="fa-solid fa-xmark text-center p-1 text-danger"></i>
                    </button>
                </div>
                <img src="${image}"
                    alt="profile"
                    style="border-radius: 10px; width: 100px; height: 100px; object-fit: cover;"
                    class="img-fluid" />
            </div>
            `;
    }).join(' ');
    $("#ImagesBanner1Previews").append(`
        ${renderImages}
    `);
}

function clickToRemoveImagesBannerUPD(index) {
    Array_BannerOne.splice(index, 1)
    $("#ImagesBannerOnePreviewsUPD").html('');
    const renderImages = Array_BannerOne.map((image, index) => {
        return `
            <div class="filterItem" style="display: inline-block; margin-right: 10px;">
                <div style="position: relative;text-align: end;">
                    <button type="button" class="btn btn-close btn-sm bg-transparent"  onclick="clickToRemoveImagesBanner(${index})">
                        <i class="fa-solid fa-xmark text-center p-1 text-danger"></i>
                    </button>
                </div>
                <img src="${image}"
                    alt="profile"
                    style="border-radius: 10px; width: 100px; height: 100px; object-fit: cover;"
                    class="img-fluid" />
            </div>
            `;
    }).join(' ');
    $("#ImagesBannerOnePreviewsUPD").append(`
        ${renderImages}
    `);
}

function clickToRemoveImages(index) {
    ArrayOfProducts.splice(index, 1);
    $("#ProductImagePreviews").html('');
    const renderImages = ArrayOfProducts.map((image, index) => {
        return `
            <div class="filterItem" style="display: inline-block; margin-right: 10px;">
                <div style="position: relative;text-align: end;">
                    <button type="button" class="btn btn-close btn-sm bg-transparent"  onclick="clickToRemoveImages(${index})">
                        <i class="fa-solid fa-xmark text-center p-1 text-danger"></i>
                    </button>
                </div>
                <img src="${image}"
                    alt="profile"
                    style="border-radius: 10px; width: 100px; height: 100px; object-fit: cover;"
                    class="img-fluid" />
            </div>
            `;
    }).join(' ');
    $("#ProductImagePreviews").append(`
        ${renderImages}
    `);

}


function ClickToUplaodFilesUPD(value, NAME) {
    if (value === 'uploadImageLogoUPD') {
        const ref = firebase.storage().ref();
        const fileInput = document.getElementById("uploadImageLogoUPD");
        const file = fileInput.files[0];
        if (file) {
            const contentType = file.type;
            document.getElementById('previewImgLOGOUPD').src = 'https://i.gifer.com/origin/34/34338d26023e5515f6cc8969aa027bca.gif';
            if (contentType.startsWith("image/")) {
                const name = file.name;
                const metadata = {
                    contentType: contentType
                };

                const task = ref.child(`${NAME}/` + name).put(file, metadata);

                task
                    .then(snapshot => snapshot.ref.getDownloadURL())
                    .then((url) => {
                        UplaodedLogoURL = url;
                        console.log(UplaodedLogoURL);
                        document.getElementById('previewImgLOGOUPD').src = url;
                    })
                    .catch((error) => {
                        swal(error.message);
                    });
            } else {
                swal("Please upload a valid image or video file");
            }
        } else {
            swal("Please upload a Logo file");
        }
    } else if (NAME === 'imagesinputFieldUPD') {
        const ref = firebase.storage().ref();
        const fileInput = document.getElementById("imagesinputFieldUPD");
        const file = fileInput.files[0];
        if (file) {
            const contentType = file.type;
            document.getElementById(value).innerHTML = '<i class="fa-solid fa-circle-notch fa-spin fa-lg"></i> Uploading';
            if (contentType.startsWith("image/")) {
                const name = file.name;
                const metadata = {
                    contentType: contentType
                };

                const task = ref.child(`IMAGES/` + name).put(file, metadata);

                task
                    .then(snapshot => snapshot.ref.getDownloadURL())
                    .then((url) => {
                        UplaodedImageURL = url;
                        console.log(UplaodedImageURL);
                        document.getElementById('ImagesPreviewsUPD').innerHTML = `<img src="${url}" style="width:150px; height:150px; object-fit:contain;" alt="PreviewIamge" />`;
                        document.getElementById(value).innerHTML = '<i class="fa-solid fa-upload"></i> Upload';
                    })
                    .catch((error) => {
                        swal(error.message);
                    });
            } else {
                swal("Please upload a valid image or video file");
            }
        } else {
            document.getElementById(value).innerHTML = '<i class="fa-solid fa-upload"></i> Upload';
            swal("Please upload a Image file");
        }
    } else if (NAME === 'videosinputFieldUPD') {
        const ref = firebase.storage().ref();
        const fileInput = document.getElementById("videosinputFieldUPD");
        const file = fileInput.files[0];
        if (file) {
            const contentType = file.type;
            document.getElementById(value).innerHTML = '<i class="fa-solid fa-circle-notch fa-spin fa-lg"></i> Uploading';
            if (contentType.startsWith("video/")) {
                const name = file.name;
                const metadata = {
                    contentType: contentType
                };

                const task = ref.child(`VIDEOS/` + name).put(file, metadata);

                task
                    .then(snapshot => snapshot.ref.getDownloadURL())
                    .then((url) => {
                        UplaodedVideoURL = url;
                        document.getElementById('VideosPreviewsUPD').innerHTML = `<iframe src="${url}" style="width: 100%; height: 250px;" frameborder="0"></iframe>`;
                        console.log(UplaodedVideoURL)
                        document.getElementById(value).innerHTML = 'Uplaod'
                    })
                    .catch((error) => {
                        swal(error.message);
                    });
            } else {
                swal("Please upload a valid image or video file");
                document.getElementById(value).innerHTML = 'Uplaod'
            }
        } else {
            swal("Please upload a Video file");
        }
    } else if (value === 'uploadImageProductUPD') {
        const ref = firebase.storage().ref();
        const fileInput = document.getElementById("uploadImageProductUPD");
        const files = fileInput.files;

        if (files.length > 0) {
            // Array to store uploaded URLs
            const uploadedURLs = [];

            const uploadFile = (index) => {
                if (index < files.length) {
                    const file = files[index];

                    document.getElementById('previewImgPRODUCTUPD').src = 'https://media3.giphy.com/media/NgEAblIYpqSlwpj15O/giphy.gif?cid=6c09b952zbqcynkyb8npq8cusnnsa5nr3e6e4ydfhhes2km2&ep=v1_stickers_related&rid=giphy.gif&ct=s';

                    const contentType = file.type;
                    if (contentType.startsWith("image/")) {
                        const name = file.name;
                        const metadata = {
                            contentType: contentType
                        };

                        const task = ref.child(`${NAME}/` + name).put(file, metadata);

                        task
                            .then(snapshot => snapshot.ref.getDownloadURL())
                            .then((url) => {
                                uploadedURLs.push(url);
                                ArrayOfProducts.push(url);

                                if (index === files.length - 1) {
                                    // Last file uploaded, trigger further actions
                                    document.getElementById('previewImgPRODUCTUPD').src = 'https://cdn-icons-png.flaticon.com/512/126/126477.png';
                                    console.log("All files uploaded:", uploadedURLs);
                                }
                                uploadFile(index + 1);
                            }).then(() => {
                                $("#ProductImagePreviewsUPD").html('');
                                const renderImages = ArrayOfProducts.map((image, index) => {
                                    return `
                                        <div class="filterItem" style="display: inline-block; margin-right: 10px;">
                                            <div style="position: relative;text-align: end;">
                                                <button type="button" class="btn btn-close btn-sm bg-transparent"  onclick="clickToRemoveImages(${index})">
                                                    <i class="fa-solid fa-xmark text-center p-1 text-danger"></i>
                                                </button>
                                            </div>
                                            <img src="${image}"
                                                alt="profile"
                                                style="border-radius: 10px; width: 100px; height: 100px; object-fit: cover;"
                                                class="img-fluid" />
                                        </div>
                                        `;
                                }).join(' ');
                                $("#ProductImagePreviewsUPD").append(`
                                    ${renderImages}
                                `);

                            })
                            .catch((error) => {
                                swal(error.message);
                            });
                    } else {
                        swal("Please upload valid image or video files");
                    }
                }
            };

            // Start uploading files
            uploadFile(0);
        } else {
            swal("Please upload valid image or video files");
        }
    } else if (NAME === 'bannerOneUPD') {
        const ref = firebase.storage().ref();
        const fileInput = document.getElementById("bannerOneUPD");
        const files = fileInput.files;

        if (files.length > 0) {
            // Array to store uploaded URLs
            const uploadedURLs = [];

            const uploadFile = (index) => {
                if (index < files.length) {
                    const file = files[index];
                    const contentType = file.type;
                    document.getElementById(value).innerHTML = '<i class="fa-solid fa-circle-notch fa-spin fa-lg"></i> Uploading';
                    if (contentType.startsWith("image/")) {
                        const name = file.name;
                        const metadata = {
                            contentType: contentType
                        };

                        const task = ref.child(`BANNERS/` + name).put(file, metadata);

                        task
                            .then(snapshot => snapshot.ref.getDownloadURL())
                            .then((url) => {
                                uploadedURLs.push(url);
                                Array_BannerOne.push(url);

                                if (index === files.length - 1) {
                                    document.getElementById(value).innerHTML = '<i class="fa-solid fa-upload"></i> Upload';
                                    console.log("All files uploaded:", uploadedURLs);
                                }
                                uploadFile(index + 1);

                            }).then(() => {
                                $("#ImagesBannerOnePreviewsUPD").html('');
                                const renderImages = Array_BannerOne.map((image, index) => {
                                    return `
                                        <div class="filterItem" style="display: inline-block; margin-right: 10px;">
                                            <div style="position: relative;text-align: end;">
                                                <button type="button" class="btn btn-close btn-sm bg-transparent"  onclick="clickToRemoveImagesBanner(${index})">
                                                    <i class="fa-solid fa-xmark text-center p-1 text-danger"></i>
                                                </button>
                                            </div>
                                            <img src="${image}"
                                                alt="profile"
                                                style="border-radius: 10px; width: 100px; height: 100px; object-fit: cover;"
                                                class="img-fluid" />
                                        </div>
                                        `;
                                }).join(' ');
                                $("#ImagesBannerOnePreviewsUPD").append(`
                                    ${renderImages}
                                `);
                            })
                            .catch((error) => {
                                document.getElementById(value).innerHTML = '<i class="fa-solid fa-upload"></i> Upload';
                                swal(error.message);
                            });
                    } else {
                        document.getElementById(value).innerHTML = 'Upload';
                        swal("Please upload valid image or video files");
                    }
                }
            };

            // Start uploading files
            uploadFile(0);
        } else {
            swal("Please upload valid image or video files");
        }
    } else if (NAME === 'bannerTwoUPD') {
        const ref = firebase.storage().ref();
        const fileInput = document.getElementById("bannerTwoUPD");
        const file = fileInput.files[0];
        if (file) {
            const contentType = file.type;
            if (contentType.startsWith("image/")) {
                const name = file.name;
                const metadata = {
                    contentType: contentType
                };

                document.getElementById(value).innerHTML = '<i class="fa-solid fa-circle-notch fa-spin fa-lg"></i> Uploading';
                const task = ref.child(`IMAGES/` + name).put(file, metadata);

                task
                    .then(snapshot => snapshot.ref.getDownloadURL())
                    .then((url) => {
                        UplaodedImageURLBanner = url;
                        console.log(UplaodedImageURL);
                        document.getElementById('ImagesBannerTwoPreviewsUPD').innerHTML = `<img src="${url}" style="width:150px; height:150px; object-fit:contain;" alt="PreviewIamge" />`;
                        document.getElementById(value).innerHTML = '<i class="fa-solid fa-upload"></i> Uplaod';
                    })
                    .catch((error) => {
                        document.getElementById(value).innerHTML = '<i class="fa-solid fa-upload"></i> Uplaod'
                        swal(error.message);
                    });
            } else {
                swal("Please upload a valid image or video file");
            }
        } else {
            document.getElementById(value).innerHTML = '<i class="fa-solid fa-upload"></i> Uplaod'
            swal("Please upload a Image file");
        }
    }


}



var UPDATESHOPDOCID = '';

var landUnits = [" ", "गुंठा", "बिघा", "एकर", "हेक्टर", "चौरस फूट"];
var शेतमाल = [" ", "kg", "ml", "क्विंटल", "टन", "बॅग", "बोनी", "पीस"];
var अवजारे_व_वाहने = [" ", "KG", "ML", "बॅग", "पीस"];
var भाडेतत्वावर_सेवा = [" ", "भाडे कशानुसार घेता.?(तास/गुंठा/एकर/दिवस)", "तास", "दिवस", "गुंठा", "एकर", "हेक्टर"];
var बी_बियाणे_खरेदी_विक्री = [" ", "KG", "बॅग"];
var रोपवाटीका = [" ", "युनिट", "नग", "पिशवी", "ट्रे"];
var खते = [" ", "युनिट", "Kg", "टन", "ट्रॉली"];

var कामगार = [" ", "युनिट", "तास", "दिवस", "महिना", "वर्ष"];
var प्लंबर = [" ", "युनिट", "तास", "दिवस"];

var शेळी_मेंढीपालन = [" ", "युनिट", "नग", "KG"];
var दुग्धव्यवसाय = [" ", "युनिट", "Liter", "Ml"];
var शेतीविषयक_सेवा = [" ", "युनिट", "तास", "दिवस"];

var कृषी_प्रक्रीया_उद्योग = [" ", "युनिट", "नग", "KG", "Ltr"];
var इतर_व्यवसाय = [" ", "युनिट", "नग", "KG", "Ltr", "cane"];

var CATEGORIES = ["शेतमाल", "खत दुकान / कृषी सेवा केंद्र", "भाडेतत्वावर सेवा", "रोपवाटीका", "खते", "अवजारे व वाहने", "जमीन खरेदी विक्री", "पशू खरेदी विक्री", "बी-बियाणे खरेदी विक्री", "शेतीपूरक व्यवसाय", "कृषी पर्यटन केंद्र", "मजूर/कामगार/चिटबाॅय", "प्लंबर/वायरमन", "पशू चिकित्सक", "पोल्ट्री फार्म", "शेळी/मेंढीपालन", "दुग्धव्यवसाय", "शेतीविषयक सेवा", "कृषी प्रक्रीया उद्योग", "इतर व्यवसाय"];

var LAT_LNG = {};
var GEOFIRELOCATION = '';
var GEOFIRELOCATIONSHOP = '';
var SHOPINFO = {};


(function () {
    $("#shopCategory").empty();
    $("#shopCategoryUPD").empty();
    $("#shopCategory").append(`<option value="" selected disabled>Select Category</option>`);
    $("#shopCategoryUPD").append(`<option value="" selected disabled>Select Category</option>`);
    CATEGORIES.forEach((category) => {
        $("#shopCategory").append(`<option value="${category}">${category}</option>`);
        $("#shopCategoryUPD").append(`<option value="${category}">${category}</option>`);
    })
})();


function ClickTOpenMap() {
    mapCor({ lat: 20.984933284425995, lng: 75.55525442317627 }, 'Add');
}

function mapCor(coordinate, status) {
    console.log(coordinate)
    const map = new google.maps.Map(document.getElementById('map'), {
        center: coordinate,
        zoom: 8
    });

    const marker = new google.maps.Marker({
        map: map,
        position: map.getCenter(),
        draggable: true
    });

    // Add click event listener to get coordinates
    map.addListener('click', function (event) {
        const clickedLocation = event.latLng;
        // Update marker position
        marker.setPosition(clickedLocation);
        LAT_LNG.lat = clickedLocation.lat();
        LAT_LNG.lng = clickedLocation.lng();
        const latitudeDMS = convertDMS(clickedLocation.lat());
        const longitudeDMS = convertDMS(clickedLocation.lng());
        console.log(LAT_LNG);
        if (status === 'Add') {
            document.getElementById('addressCoordinates').value = `${latitudeDMS}N ${longitudeDMS}E`;
        } else {
            document.getElementById('addressCoordinatesUPD').value = `${latitudeDMS}N ${longitudeDMS}E`;
        }
        GEOFIRELOCATION = (clickedLocation.lat() + 90) * 180 + clickedLocation.lng();
        console.log(GEOFIRELOCATION);
    });
};

function ClickTOpenMapShop(params) {
    console.log(params)
    mapCorShop({ lat: 20.984933284425995, lng: 75.55525442317627 }, params);
}

function mapCorShop(coordinate, status) {

    const map = new google.maps.Map(document.getElementById('map'), {
        center: coordinate,
        zoom: 8
    });

    const marker = new google.maps.Marker({
        map: map,
        position: map.getCenter(),
        draggable: true
    });

    // Add click event listener to get coordinates
    map.addListener('click', function (event) {
        const clickedLocation = event.latLng;
        // Update marker position
        marker.setPosition(clickedLocation);
        LAT_LNG.lat = clickedLocation.lat();
        LAT_LNG.lng = clickedLocation.lng();
        const latitudeDMS = convertDMS(clickedLocation.lat());
        const longitudeDMS = convertDMS(clickedLocation.lng());
        console.log(LAT_LNG);
        if (status === 'updateShop') {
            document.getElementById('addressCoordinatesUpdate').value = `${latitudeDMS}N ${longitudeDMS}E`;
        } else {

            document.getElementById('addressCoordinatesAdd').value = `${latitudeDMS}N ${longitudeDMS}E`;
        }
        GEOFIRELOCATIONSHOP = (clickedLocation.lat() + 90) * 180 + clickedLocation.lng();
        console.log(GEOFIRELOCATIONSHOP);

    });
};

function validatePhoneNumber(phoneNumber) {
    // Regular expression pattern for a phone number with country code +91 and 10 digits
    const phonePattern = /^\+91\d{10}$/;

    if (!phonePattern.test(phoneNumber)) {
        swal(' Opps :-)', 'Please make sure the phone number is in the format +91XXXXXXXXXX (10 digits before +91).', 'warning');
        return false;
    } else {
        return true;
    }
}


function ClickTOCreateShop(id) {
    console.log(id)

    var previewImgLOGO = document.getElementById('previewImgLOGO');
    var shopName = document.getElementById('shopName');
    var shopCategory = document.getElementById('shopCategoryUPD');
    var shopFounder = document.getElementById('shopFounder');
    var shopDescription = document.getElementById('shopDescription');
    var shopLocation = document.getElementById('shopLocation');
    var shopEmail = document.getElementById('shopEmail');
    var shopContact = document.getElementById('shopContact');
    var shopWhatsApp = document.getElementById('shopWhatsApp');
    var bannerName = document.getElementById('bannerName');
    var VideoFile = document.getElementById('VideoFile')
    var facebookURL = document.getElementById('facebookURL')
    var instagramURL = document.getElementById('instagramURL')
    var youtubeURL = document.getElementById('youtubeURL')

    if (
        previewImgLOGO.src !== ('' || 'https://cdn-icons-png.flaticon.com/512/126/126477.png') &&
        shopCategory.value !== '' &&
        shopName.value !== '' &&
        shopFounder.value !== '' &&
        shopDescription.value !== '' &&
        shopLocation.value !== '' &&
        shopEmail.value !== '' &&
        validatePhoneNumber(shopContact.value) === true &&
        validatePhoneNumber(shopWhatsApp.value) === true &&
        bannerName.value !== '' &&
        UplaodedImageURL !== '' &&
        UplaodedImageURLBanner !== '' &&
        Array_BannerOne.length !== 0
    ) {
        document.getElementById(id).innerHTML = '<i class="fa-solid fa-spinner fa-spin fa-lg text-white"></i>';

        document.getElementById('error-categoryadd').classList.remove('text-danger');
        document.getElementById('error-name').classList.remove('text-danger');
        document.getElementById('error-founder').classList.remove('text-danger');
        document.getElementById('error-descr').classList.remove('text-danger');
        document.getElementById('error-location').classList.remove('text-danger');
        document.getElementById('error-email').classList.remove('text-danger');
        document.getElementById('error-number').classList.remove('text-danger');
        document.getElementById('error-whatsapp').classList.remove('text-danger');

        const SHOPSNAME = createKeywords(shopName.value);
        const SHOPCONTACT = createKeywords(shopContact.value);
        const SHOPFOUNDER = createKeywords(shopFounder.value);

        const KEYWORDS = [...SHOPSNAME, ...SHOPCONTACT, ...SHOPFOUNDER]
        var SHOPDOCID = firebase.firestore().collection('Shops').doc().id;

        const ShopDocumentID = shopName.value.replace(/\s+/g, '_');
        console.log(ShopDocumentID)
        firebase.firestore().collection('Shops').doc(ShopDocumentID).set({
            userDocID: USERSAUTHDOCID ? USERSAUTHDOCID : '',
            shopLogo: previewImgLOGO.src,
            shopName: shopName.value,
            categorySelected: shopCategory.value,
            founderName: shopFounder.value,
            description: shopDescription.value,
            location: shopLocation.value,
            geoFireLocation: GEOFIRELOCATIONSHOP,
            latitude: LAT_LNG.lat,
            longitude: LAT_LNG.lng,
            keywords: KEYWORDS,
            editUniqueId: randomAdminEditUniqueId,
            facebook: facebookURL.value,
            instagram: instagramURL.value,
            youtube: youtubeURL.value,
            email: shopEmail.value,
            contactNumber: shopContact.value,
            whatsAppNumber: shopWhatsApp.value,
            ImageURL: UplaodedImageURL,
            VideoURL: VideoFile.value,
            views: 0,
            date: firebase.firestore.Timestamp.fromDate(new Date()).toDate()
        }).then(() => {
            swal("Successfully!", "Data Successfully Added...!", "success").then(() => {
                firebase.firestore().collection('Shops').doc(ShopDocumentID).collection("Banners").doc('BannerSection').set({
                    userauthid: USERSAUTHDOCID ? USERSAUTHDOCID : '',
                    shopOwnerId: SHOPDOCID,
                    bannerName: bannerName.value,
                    bannerImages: Array_BannerOne,
                    backGroundBanner: UplaodedImageURLBanner,
                    date: firebase.firestore.Timestamp.fromDate(new Date()).toDate()
                })
                previewImgLOGO.src = 'https://cdn-icons-png.flaticon.com/512/126/126477.png';
                shopName.value = '';
                shopCategory.value = '';
                shopFounder.value = '';
                shopDescription.value = '';
                shopContact.value = '';
                shopLocation.value = '';
                shopEmail.value = '';
                shopWhatsApp.value = '';
                ImagesPreviews.innerHTML = '';
                facebookURL.value = '';
                instagramURL.value = '';
                youtubeURL.value = '';
                GEOFIRELOCATIONSHOP = '';
                UplaodedImageURL = '';

                UplaodedImageURLBanner = '';
                Array_BannerOne = [];

                document.getElementById("imagesinputField").value = '';
                document.getElementById(id).innerHTML = 'Create Shop';
                $(".bd-shop-modal-lg").modal('hide');
                window.location.reload();

                document.querySelectorAll('.modal-backdrop').forEach(function (element) {
                    element.classList.remove('modal-backdrop');
                });
            })
        })

    } else {
        document.getElementById(id).innerHTML = 'Create Shop';
        if (shopCategory.value === '') {
            document.getElementById('error-categoryadd').classList.add('text-danger');
        } else {
            document.getElementById('error-categoryadd').classList.remove('text-danger');
        }
        if (shopName.value === '') {
            document.getElementById('error-name').classList.add('text-danger');
        } else {
            document.getElementById('error-name').classList.remove('text-danger');
        }
        if (shopFounder.value === '') {
            document.getElementById('error-founder').classList.add('text-danger');
        } else {
            document.getElementById('error-founder').classList.remove('text-danger');
        }
        if (shopDescription.value === '') {
            document.getElementById('error-descr').classList.add('text-danger');
        } else {
            document.getElementById('error-descr').classList.remove('text-danger');
        }
        if (shopLocation.value === '') {
            document.getElementById('error-location').classList.add('text-danger');
        } else {
            document.getElementById('error-location').classList.remove('text-danger');
        }
        if (shopEmail.value === '') {
            document.getElementById('error-email').classList.add('text-danger');
        } else {
            document.getElementById('error-email').classList.remove('text-danger');
        }
        if (validatePhoneNumber(shopContact.value) === false) {
            document.getElementById('error-number').classList.add('text-danger');
        } else {
            document.getElementById('error-number').classList.remove('text-danger');
        }
        if (validatePhoneNumber(shopWhatsApp.value) === false) {
            document.getElementById('error-whatsapp').classList.add('text-danger');
        } else {
            document.getElementById('error-whatsapp').classList.remove('text-danger');
        }
        if (UplaodedImageURL === '') {
            document.getElementById('error-uploaded').classList.add('text-danger');
        } else {
            document.getElementById('error-uploaded').classList.remove('text-danger');
        }
        if (previewImgLOGO.src === ('' || 'https://cdn-icons-png.flaticon.com/512/126/126477.png')) {
            document.getElementById('error-logo').classList.add('text-danger');
        } else {
            document.getElementById('error-logo').classList.remove('text-danger');
        }
        if (UplaodedImageURLBanner === '') {
            swal("Please Upload Banner 2 Image")
        }
        if (Array_BannerOne.length === 0) {
            swal("Please Upload Banner 1 Images")
        }

    }

}

function clickToClearTheCreateShopInfo() {

    var previewImgLOGO = document.getElementById('previewImgLOGO');
    var shopName = document.getElementById('shopName');
    var shopCategory = document.getElementById('shopCategory');
    var shopFounder = document.getElementById('shopFounder');
    var shopDescription = document.getElementById('shopDescription');
    var shopLocation = document.getElementById('shopLocation');
    var shopEmail = document.getElementById('shopEmail');
    var shopContact = document.getElementById('shopContact');
    var shopWhatsApp = document.getElementById('shopWhatsApp');
    var bannerName = document.getElementById('bannerName');
    // var VideoFile = document.getElementById('VideoFile')
    var facebookURL = document.getElementById('facebookURL');
    var instagramURL = document.getElementById('instagramURL');
    var youtubeURL = document.getElementById('youtubeURL');


    previewImgLOGO.src = 'https://cdn-icons-png.flaticon.com/512/126/126477.png';
    shopName.value = '';
    shopCategory.value = '';
    shopFounder.value = '';
    shopDescription.value = '';
    shopContact.value = '';
    shopLocation.value = '';
    shopEmail.value = '';
    shopWhatsApp.value = '';
    ImagesPreviews.innerHTML = '';
    facebookURL.value = '';
    instagramURL.value = '';
    bannerName.value = '';
    youtubeURL.value = '';
    GEOFIRELOCATIONSHOP = '';
    UplaodedImageURL = '';

    UplaodedImageURLBanner = '';
    Array_BannerOne = [];

    document.getElementById("imagesinputField").value = '';
}



function ClickToEdit() {
    var previewImgLOGO = document.getElementById('previewImgLOGOUPD');
    var shopName = document.getElementById('shopNameUPD');
    var shopCategory = document.getElementById('shopCategoryUPD');
    var shopFounder = document.getElementById('shopFounderUPD');
    var shopDescription = document.getElementById('shopDescriptionUPD');
    var shopLocation = document.getElementById('shopLocationUPD');
    var shopEmail = document.getElementById('shopEmailUPD');
    var shopContact = document.getElementById('shopContactUPD');
    var shopWhatsApp = document.getElementById('shopWhatsAppUPD');
    var bannerName = document.getElementById('bannerNameUPD');
    var VideoFile = document.getElementById('VideoFileUPD')
    var facebookURL = document.getElementById('facebookURLUPD')
    var instagramURL = document.getElementById('instagramURLUPD')
    var youtubeURL = document.getElementById('youtubeURLUPD')
    console.log(USERSAUTHDOCID);
    firebase.firestore().collection('Shops').where('userDocID', '==', USERSAUTHDOCID).get().then((querySnapshot) => {
        querySnapshot.forEach((doc) => {
            UPDATESHOPDOCID = doc.id;
            UplaodedImageURL = doc.data().ImageURL;
            UplaodedLogoURL = doc.data().shopLogo;
            VideoFile.value = doc.data().VideoURL;
            facebookURL.value = doc.data().facebook;
            instagramURL.value = doc.data().instagram;
            youtubeURL.value = doc.data().youtube;
            previewImgLOGO.src = doc.data().shopLogo;
            shopName.value = doc.data().shopName;
            shopFounder.value = doc.data().founderName;
            shopDescription.value = doc.data().description;
            shopLocation.value = doc.data().location;
            shopEmail.value = doc.data().email;
            shopContact.value = doc.data().contactNumber;
            shopWhatsApp.value = doc.data().whatsAppNumber;
            shopCategory.value = doc.data().categorySelected;
            LAT_LNG = {
                lat: doc.data().latitude,
                lng: doc.data().longitude
            };

            GEOFIRELOCATIONSHOP = doc.data().geoFireLocation || (Number(doc.data().latitude) + 90) * 180 + Number(doc.data().longitude);
            mapCorShop(LAT_LNG);

            const latitudeDMS = convertDMS(doc.data().latitude);
            const longitudeDMS = convertDMS(doc.data().longitude);
            document.getElementById('addressCoordinatesUpdate').value = `${latitudeDMS}N ${longitudeDMS}E`;

            if (doc.data().ImageURL) {
                document.getElementById('ImagesPreviewsUPD').innerHTML = `<img src="${doc.data().ImageURL}" style="width:150px; height:150px; object-fit:contain;" alt="PreviewIamge" />`;
            }

            firebase.firestore().collection('Shops').doc(doc.id).collection('Banners').doc('BannerSection').get().then((doc) => {

                if (doc.exists) {
                    bannerName.value = doc.data().bannerName;
                    Array_BannerOne = doc.data().bannerImages;
                    UplaodedImageURLBanner = doc.data().backGroundBanner;
                    if (doc.data().backGroundBanner !== 0) {
                        document.getElementById('ImagesBannerTwoPreviewsUPD').innerHTML = `<img src="${doc.data().backGroundBanner}" style="width:150px; height:150px; object-fit:contain;" alt="PreviewIamge" />`;
                    } else {
                        document.getElementById('ImagesBannerTwoPreviewsUPD').innerHTML = '';
                    }
                    if (doc.data().bannerImages) {
                        $("#ImagesBannerOnePreviewsUPD").html('');
                        const renderImages = Array_BannerOne.map((image, index) => {
                            return `
                                    <div class="filterItem" style="display: inline-block; margin-right: 10px;">
                                        <div style="position: relative;text-align: end;">
                                            <button type="button" class="btn btn-close btn-sm bg-transparent"  onclick="clickToRemoveImagesBannerUPD(${index})">
                                                <i class="fa-solid fa-xmark text-center p-1 text-danger"></i>
                                            </button>
                                        </div>
                                        <img src="${image}"
                                            alt="profile"
                                            style="border-radius: 10px; width: 100px; height: 100px; object-fit: cover;"
                                            class="img-fluid" />
                                    </div>
                                    `;
                        }).join(' ');
                        $("#ImagesBannerOnePreviewsUPD").append(`
                                ${renderImages}
                            `);
                    }
                    // return;
                }

            })
        })
    })

}

function ClickTOUpdateCreateShop(id) {
    console.log(id)
    console.log(UPDATESHOPDOCID)

    var previewImgLOGO = document.getElementById('previewImgLOGOUPD');
    var shopName = document.getElementById('shopNameUPD');
    var shopCategory = document.getElementById('shopCategoryUPD');
    var shopFounder = document.getElementById('shopFounderUPD');
    var shopDescription = document.getElementById('shopDescriptionUPD');
    var shopLocation = document.getElementById('shopLocationUPD');
    var shopEmail = document.getElementById('shopEmailUPD');
    var shopContact = document.getElementById('shopContactUPD');
    var shopWhatsApp = document.getElementById('shopWhatsAppUPD');
    var VideoFile = document.getElementById('VideoFileUPD')
    var bannerName = document.getElementById('bannerNameUPD')
    var facebookURL = document.getElementById('facebookURLUPD')
    var instagramURL = document.getElementById('instagramURLUPD')
    var youtubeURL = document.getElementById('youtubeURLUPD')

    if (
        previewImgLOGO.src !== ('' || 'https://cdn-icons-png.flaticon.com/512/126/126477.png') &&
        shopName.value !== '' &&
        shopFounder.value !== '' &&
        shopDescription.value !== '' &&
        shopLocation.value !== '' &&
        shopEmail.value !== '' &&
        validatePhoneNumber(shopContact.value) === true &&
        validatePhoneNumber(shopWhatsApp.value) === true &&
        (UplaodedImageURL !== '' || UplaodedVideoURL !== '')
    ) {
        document.getElementById(id).innerHTML = '<i class="fa-solid fa-spinner fa-spin fa-lg text-white"></i>';

        document.getElementById('error-categoryupd').classList.remove('text-danger');
        document.getElementById('error-name-u').classList.remove('text-danger');
        document.getElementById('error-founder-u').classList.remove('text-danger');
        document.getElementById('error-descr-u').classList.remove('text-danger');
        document.getElementById('error-location-u').classList.remove('text-danger');
        document.getElementById('error-email-u').classList.remove('text-danger');
        document.getElementById('error-number-u').classList.remove('text-danger');
        document.getElementById('error-whatsapp-u').classList.remove('text-danger');

        const SHOPSNAME = createKeywords(shopName.value);
        const SHOPCONTACT = createKeywords(shopContact.value);
        const SHOPFOUNDER = createKeywords(shopFounder.value);

        const KEYWORDS = [...SHOPSNAME, ...SHOPCONTACT, ...SHOPFOUNDER]


        firebase.firestore().collection('Shops').doc(UPDATESHOPDOCID).update({
            userDocID: USERSAUTHDOCID ? USERSAUTHDOCID : '',
            shopLogo: previewImgLOGO.src,
            shopName: shopName.value,
            categorySelected: shopCategory.value,
            founderName: shopFounder.value,
            description: shopDescription.value,
            location: shopLocation.value,
            facebook: facebookURL.value,
            instagram: instagramURL.value,
            youtube: youtubeURL.value,
            keywords: KEYWORDS,
            editUniqueId: randomAdminEditUniqueId,
            email: shopEmail.value,
            geoFireLocation: GEOFIRELOCATIONSHOP,
            latitude: LAT_LNG.lat,
            longitude: LAT_LNG.lng,
            contactNumber: shopContact.value,
            whatsAppNumber: shopWhatsApp.value,
            ImageURL: UplaodedImageURL,
            VideoURL: VideoFile.value,
            views: 0,
            // date: firebase.firestore.Timestamp.fromDate(new Date()).toDate()
        }).then(() => {
            firebase.firestore().collection('Shops').doc(UPDATESHOPDOCID).collection("Banners").doc('BannerSection').set({
                userauthid: USERSAUTHDOCID ? USERSAUTHDOCID : '',
                shopOwnerId: UPDATESHOPDOCID,
                bannerName: bannerName.value,
                bannerImages: Array_BannerOne,
                backGroundBanner: UplaodedImageURLBanner,
                date: firebase.firestore.Timestamp.fromDate(new Date()).toDate()
            })
            swal("Successfully!", "Data Successfully Updated...!", "success").then(() => {
                previewImgLOGO.src = 'https://cdn-icons-png.flaticon.com/512/126/126477.png';
                shopName.value = '';
                shopFounder.value = '';
                shopDescription.value = '';
                shopContact.value = '';
                bannerName.value = '';
                shopLocation.value = '';
                shopEmail.value = '';
                shopWhatsApp.value = '';
                facebookURL.value = '';
                instagramURL.value = '';
                youtubeURL.value = '';
                VideoFile.value = '';
                ImagesPreviews.innerHTML = '';
                UplaodedImageURL = '';
                GEOFIRELOCATIONSHOP = '';
                UplaodedImageURLBanner = '';
                document.getElementById("imagesinputField").value = '';
                document.getElementById(id).innerHTML = 'Update';
                Array_BannerOne = [];
                window.location.reload();
                $(".bd-shopup-modal-lg").modal('hide');
                document.querySelectorAll('.modal-backdrop').forEach(function (element) {
                    element.classList.remove('modal-backdrop');
                });

            })
        })

    } else {
        document.getElementById(id).innerHTML = 'Update';
        if (shopCategory.value === '') {
            document.getElementById('error-categoryupd').classList.add('text-danger');
        } else {
            document.getElementById('error-categoryupd').classList.remove('text-danger');
        }
        if (shopName.value === '') {
            document.getElementById('error-name-u').classList.add('text-danger');
        } else {
            document.getElementById('error-name-u').classList.remove('text-danger');
        }
        if (shopFounder.value === '') {
            document.getElementById('error-founder-u').classList.add('text-danger');
        } else {
            document.getElementById('error-founder-u').classList.remove('text-danger');
        }
        if (shopDescription.value === '') {
            document.getElementById('error-descr-u').classList.add('text-danger');
        } else {
            document.getElementById('error-descr-u').classList.remove('text-danger');
        }
        if (shopLocation.value === '') {
            document.getElementById('error-location-u').classList.add('text-danger');
        } else {
            document.getElementById('error-location-u').classList.remove('text-danger');
        }
        if (shopEmail.value === '') {
            document.getElementById('error-email-u').classList.add('text-danger');
        } else {
            document.getElementById('error-email-u').classList.remove('text-danger');
        }
        if (validatePhoneNumber(shopContact.value) === false) {
            document.getElementById('error-number-u').classList.add('text-danger');
        } else {
            document.getElementById('error-number-u').classList.remove('text-danger');
        }
        if (validatePhoneNumber(shopWhatsApp.value) === false) {
            document.getElementById('error-whatsapp-u').classList.add('text-danger');
        } else {
            document.getElementById('error-whatsapp-u').classList.remove('text-danger');
        }
        if (UplaodedImageURL === '' || UplaodedVideoURL === '') {
            document.getElementById('error-uploaded-u').classList.add('text-danger');
        } else {
            document.getElementById('error-uploaded-u').classList.remove('text-danger');
        }
        if (previewImgLOGO.src === ('' || 'https://cdn-icons-png.flaticon.com/512/126/126477.png')) {
            document.getElementById('error-logo-u').classList.add('text-danger');
        } else {
            document.getElementById('error-logo-u').classList.remove('text-danger');
        }
    }


}

function clickToClearTheUpdateShopInfo() {

    var previewImgLOGO = document.getElementById('previewImgLOGOUPD');
    var shopName = document.getElementById('shopNameUPD');
    var shopFounder = document.getElementById('shopFounderUPD');
    var shopDescription = document.getElementById('shopDescriptionUPD');
    var shopLocation = document.getElementById('shopLocationUPD');
    var shopEmail = document.getElementById('shopEmailUPD');
    var shopContact = document.getElementById('shopContactUPD');
    var shopWhatsApp = document.getElementById('shopWhatsAppUPD');
    var VideoFile = document.getElementById('VideoFileUPD')
    var bannerName = document.getElementById('bannerNameUPD')
    var facebookURL = document.getElementById('facebookURLUPD')
    var instagramURL = document.getElementById('instagramURLUPD')
    var youtubeURL = document.getElementById('youtubeURLUPD')

    previewImgLOGO.src = 'https://cdn-icons-png.flaticon.com/512/126/126477.png';
    shopName.value = '';
    shopFounder.value = '';
    shopDescription.value = '';
    shopContact.value = '';
    bannerName.value = '';
    shopLocation.value = '';
    shopEmail.value = '';
    shopWhatsApp.value = '';
    facebookURL.value = '';
    instagramURL.value = '';
    youtubeURL.value = '';
    VideoFile.value = '';
    ImagesPreviews.innerHTML = '';
    UplaodedImageURL = '';
    GEOFIRELOCATIONSHOP = '';
    UplaodedImageURLBanner = '';
    document.getElementById("imagesinputField").value = '';
    // document.getElementById(id).innerHTML = 'Update';
    Array_BannerOne = [];

}

// var Districts = []

(function () {
    $("#ProductCategory").html('<option value="" selected disabled>Choose Category</option>');
    CATEGORIES.forEach((cat) => {
        $("#ProductCategory").append(`
            <option value="${cat}">${cat}</option>
        `);
    })

    $("#ProductCategoryUPD").html('<option value="" selected disabled>Choose Category</option>');
    CATEGORIES.forEach((cat) => {
        $("#ProductCategoryUPD").append(`
            <option value="${cat}">${cat}</option>
        `);
    })
    $("#ProductCategory").change(function () {

        const category = $(this).val();
        console.log("category: ", category);

        UNITS(category, 'Units')
        // if (category == "शेतमाल") {

        //     शेतमाल.forEach((e) => {
        //         $("#Units").append(`
        //             <option value="${e}">${e}</option>
        //         `);
        //     })
        // } else if (category == "अवजारे व वाहने") {
        //     // alert("अवजारे व वाहने")

        //     अवजारे_व_वाहने.forEach((e) => {
        //         $("#Units").append(`
        //             <option value="${e}">${e}</option>
        //         `);
        //     })

        // } else if (category == "भाडेतत्वावर सेवा") {
        //     भाडेतत्वावर_सेवा.forEach((e) => {
        //         $("#Units").append(`
        //             <option value="${e}">${e}</option>
        //         `);
        //     })
        // } else if (category == "बी-बियाणे खरेदी विक्री") {
        //     बी_बियाणे_खरेदी_विक्री.forEach((e) => {
        //         $("#Units").append(`
        //             <option value="${e}">${e}</option>
        //         `);
        //     })
        // } else if (category == "रोपवाटीका") {
        //     रोपवाटीका.forEach((e) => {
        //         $("#Units").append(`
        //             <option value="${e}">${e}</option>
        //         `);
        //     })
        // } else if (category == "खते") {
        //     खते.forEach((e) => {
        //         $("#Units").append(`
        //             <option value="${e}">${e}</option>
        //         `);
        //     })
        // } else if (category == "जमीन खरेदी विक्री") {
        //     landUnits.forEach((e) => {
        //         $("#Units").append(`
        //             <option value="${e}">${e}</option>
        //         `);
        //     })
        // } else {
        //     अवजारे_व_वाहने.forEach((e) => {
        //         $("#Units").append(`
        //             <option value="${e}">${e}</option>
        //         `);
        //     })
        // }
    })


    $("#ProductCategoryUPD").change(function () {
        $("#UnitsUPD").empty('');
        const category = $(this).val();
        console.log("category: ", category);
        UNITS(category, 'UnitsUPD')

    })

    fetch(`https://us-central1-ai-search-e7e28.cloudfunctions.net/api/get/allDistricts`).then((res) => {
        return res.json();
    }).then((data) => {
        DistrictsARRAY = data;
        var selectedDist = '';
        var SelectedTah = '';
        $("#Districts").html(`<option value="" selected disabled>Choose District</option>`);
        data.forEach((dist) => {
            $("#Districts").append(`
                <option value="${dist.district}">${dist.district}</option>
            `);
        })

        $("#DistrictsUPD").html(`<option value="" selected disabled>Choose District</option>`);
        data.forEach((dist) => {
            $("#DistrictsUPD").append(`
                <option value="${dist.district}">${dist.district}</option>
            `);
        })
        $("#Districts").change(function () {
            selectedDist = $(this).val();
            $("#Tahasils").html(`<option value="" selected disabled>Choose Taluka</option>`);
            data.filter((dist) => {
                if (dist.district == selectedDist) {
                    dist.subDistricts.forEach((subDis) => {
                        $("#Tahasils").append(`<option value="${subDis.subDistrict}">${subDis.subDistrict}</option>`);
                    })
                }
            })
        });

        $("#DistrictsUPD").change(function () {
            selectedDist = $(this).val();
            $("#TahasilsUPD").html(`<option value="" selected disabled>Choose Taluka</option>`);
            data.filter((dist) => {
                if (dist.district == selectedDist) {
                    dist.subDistricts.forEach((subDis) => {
                        $("#TahasilsUPD").append(`<option value="${subDis.subDistrict}">${subDis.subDistrict}</option>`);
                    })
                }
            })
        });
        $("#Tahasils").change(function () {
            SelectedTah = $(this).val();
            $("#villages").html(`<option value="" selected disabled>Choose Village</option>`);
            data.filter((dist) => {
                if (dist.district == selectedDist) {
                    dist.subDistricts.filter((subDis) => {
                        if (subDis.subDistrict === SelectedTah) {
                            subDis.villages.forEach((village) => {
                                $("#villages").append(`
                                    <option value="${village}">${village}</option>
                                `);
                            })
                        }
                    })
                }
            })
        })
        $("#TahasilsUPD").change(function () {
            SelectedTah = $(this).val();
            $("#villagesUPD").html(`<option value="" selected disabled>Choose Village</option>`);
            data.filter((dist) => {
                if (dist.district == selectedDist) {
                    dist.subDistricts.filter((subDis) => {
                        if (subDis.subDistrict === SelectedTah) {
                            subDis.villages.forEach((village) => {
                                $("#villagesUPD").append(`
                                    <option value="${village}">${village}</option>
                                `);
                            })
                        }
                    })
                }
            })
        })
    })


}());

function UNITS(category, units) {

    $(`#${units}`).empty('');
    if (category == "शेतमाल") {

        शेतमाल.forEach((e) => {
            $(`#${units}`).append(`
                <option value="${e}">${e}</option>
            `);
        })
    } else if (category == "अवजारे व वाहने") {
        // alert("अवजारे व वाहने")

        अवजारे_व_वाहने.forEach((e) => {
            $(`#${units}`).append(`
                <option value="${e}">${e}</option>
            `);
        })

    } else if (category == "भाडेतत्वावर सेवा") {
        भाडेतत्वावर_सेवा.forEach((e) => {
            $(`#${units}`).append(`
                <option value="${e}">${e}</option>
            `);
        })
    } else if (category == "बी-बियाणे खरेदी विक्री") {
        बी_बियाणे_खरेदी_विक्री.forEach((e) => {
            $(`#${units}`).append(`
                <option value="${e}">${e}</option>
            `);
        })
    } else if (category == "रोपवाटीका") {
        रोपवाटीका.forEach((e) => {
            $(`#${units}`).append(`
                <option value="${e}">${e}</option>
            `);
        })
    } else if (category == "खते") {
        खते.forEach((e) => {
            $(`#${units}`).append(`
                <option value="${e}">${e}</option>
            `);
        })
    } else if (category == "जमीन खरेदी विक्री") {
        landUnits.forEach((e) => {
            $(`#${units}`).append(`
                <option value="${e}">${e}</option>
            `);
        })
    } else if (category == "मजूर/कामगार/चिटबाॅय") {
        कामगार.forEach((e) => {
            $(`#${units}`).append(`
                <option value="${e}">${e}</option>
            `);
        })
    } else if (category == "प्लंबर/वायरमन") {
        प्लंबर.forEach((e) => {
            $(`#${units}`).append(`
                <option value="${e}">${e}</option>
            `);
        })
    } else if (category == "दुग्धव्यवसाय") {
        दुग्धव्यवसाय.forEach((e) => {
            $(`#${units}`).append(`
                <option value="${e}">${e}</option>
            `);
        })
    } else if (category == "शेतीविषयक सेवा") {
        शेतीविषयक_सेवा.forEach((e) => {
            $(`#${units}`).append(`
                <option value="${e}">${e}</option>
            `);
        })
    } else if (category == "कृषी परक्रीया उद्योग") {
        कृषी_प्रक्रीया_उद्योग.forEach((e) => {
            $(`#${units}`).append(`
                <option value="${e}">${e}</option>
            `);
        })
    } else if (category == "शेळी/मेंढीपालन") {
        शेळी_मेंढीपालन.forEach((e) => {
            $(`#${units}`).append(`
                <option value="${e}">${e}</option>
            `);
        })
    } else if (category == "इतर व्यवसाय") {
        इतर_व्यवसाय.forEach((e) => {
            $(`#${units}`).append(`
                <option value="${e}">${e}</option>
            `);
        })
    } else {
        $(`#${units}`).append(`
            <option value=" "> </option>
        `);
    }
}


function convertDMS(coordinate) {
    const degrees = Math.floor(coordinate);
    const minutesAndSeconds = (coordinate - degrees) * 60;
    const minutes = Math.floor(minutesAndSeconds);
    const seconds = Math.round((minutesAndSeconds - minutes) * 60);

    return `${degrees}° ${minutes}' ${seconds}"`;
}


function createKeywords(name) {
    const lowercaseName = name.toLowerCase();

    const nameArray = [];

    for (let i = 0; i < lowercaseName.length; i++) {
        let substring = '';
        for (let j = 0; j <= i; j++) {
            substring += lowercaseName[j];
        }
        nameArray.push(substring);
    }
    return nameArray;
}



function ClickToAddProducts(id) {
    console.log(id);

    var ProductCategory = document.getElementById('ProductCategory');
    var ProductTitle = document.getElementById('ProductTitle');
    var Quantity = document.getElementById('Quantity');
    var Units = document.getElementById('Units');
    var ProductPrice = document.getElementById('ProductPrice');
    var discountPrice = document.getElementById('discountPrice');
    var ProductDiscount = document.getElementById('ProductDiscount');
    var Districts = document.getElementById('Districts');
    var Tahasils = document.getElementById('Tahasils');
    var villages = document.getElementById('villages');
    var PinCodeNumber = document.getElementById('PinCodeNumber');
    var ProductDesc = document.getElementById('ProductDesc');
    var addressCoordinates = document.getElementById('addressCoordinates');

    console.log(document.getElementById("user_Full_Name").innerText);
    console.log(document.getElementById("user_contact").innerText);

    console.log(SHOPINFO)
    if (

        ProductCategory.value !== '' &&
        ProductTitle.value !== '' &&
        Quantity.value !== '' &&
        Units.value !== '' &&
        ProductPrice.value !== '' &&
        discountPrice.value !== '' &&
        ProductDiscount.value !== '' &&
        Districts.value !== '' &&
        Tahasils.value !== '' &&
        villages.value !== '' &&
        PinCodeNumber.value !== '' &&
        addressCoordinates.value !== '' &&
        ArrayOfProducts.length !== 0
    ) {

        $(".bd-product-modal-lg").modal('hide');
        document.getElementById(id).innerHTML = '<i class="fa-solid fa-spinner fa-spin fa-lg text-white"></i>';
        const KEYWORDS = createKeywords(ProductTitle.value);
        console.log(KEYWORDS)
        firebase.firestore().collection('ECommerce').add({
            ownerId: USERSAUTHDOCID ? USERSAUTHDOCID : '',
            title: ProductTitle.value,
            category: ProductCategory.value,
            contactPersonName: document.getElementById("user_Full_Name").innerText,
            contactPersonNumber: document.getElementById("user_contact").innerText,
            description: ProductDesc.value,
            discount: Number(ProductDiscount.value),
            discountPrice: (discountPrice.value),
            nextPrice: Number(discountPrice.value),
            images: ArrayOfProducts,
            price: ProductPrice.value,
            district: Districts.value,
            tahsil: Tahasils.value,
            village: villages.value,
            quantity: String(Quantity.value),
            shopID: SHOPINFO.id,
            shopName: SHOPINFO.name,
            verified: true,
            keywords: KEYWORDS,
            unit: Units.value,
            pinCode: PinCodeNumber.value,
            geoFireLocation: GEOFIRELOCATION,
            latitude: String(LAT_LNG.lat),
            longitude: String(LAT_LNG.lng),
            visibility: "yes",
            date: firebase.firestore.Timestamp.fromDate(new Date()).toDate()
        }).then(() => {
            swal("Successfully", "Data Uploaded Successfully...!", "success").then(() => {

                GEOFIRELOCATION = '';
                ProductCategory.value = '';
                ProductPrice.value = '';
                ProductDiscount.value = '';
                ProductDesc.value = '';
                ProductTitle.value = '';
                Quantity.value = '';
                Units.value = '';
                Districts.value = '';
                Tahasils.value = '';
                villages.value = '';
                PinCodeNumber.value = '';
                addressCoordinates.value = '';
                ArrayOfProducts = [];
                LAT_LNG = {};
                $("#ProductImagePreviews").html('');
                renderProducts()
                document.getElementById(id).innerHTML = 'Create';

                document.querySelectorAll('.modal-backdrop').forEach(function (element) {
                    element.classList.remove('modal-backdrop');
                });

            })
        })



    } else {

        if (discountPrice.value === '') {
            swal("please Fill discountPrice")
        }
        if (ProductCategory.value === '') {
            swal("please Fill ProductCategory")
        }
        if (Quantity.value === '') {
            swal("please Fill Quantity")
        }
        if (Units.value === '') {
            swal("please Fill Units")
        }
        if (ProductPrice.value === '') {
            swal("please Fill ProductPrice")
        }
        if (ProductDiscount.value === '') {
            swal("please Fill ProductDiscount")
        }
        if (Districts.value === '') {
            swal("please Fill Districts")
        }
        if (Tahasils.value === '') {
            swal("please Fill Tahasils")
        }
        if (villages.value === '') {
            swal("please Fill villages")
        }
        if (PinCodeNumber.value === '') {
            swal("please Fill PinCodeNumber")
        }
        if (addressCoordinates.value === '') {
            swal("please Fill addressCoordinates")
        }
        if (ArrayOfProducts.length === 0) {
            swal("please Upload Product Images")
        }
    }


}


function clickToClearTheAddProductInfo() {

    var ProductCategory = document.getElementById('ProductCategory');
    var ProductTitle = document.getElementById('ProductTitle');
    var Quantity = document.getElementById('Quantity');
    var Units = document.getElementById('Units');
    var ProductPrice = document.getElementById('ProductPrice');
    var discountPrice = document.getElementById('discountPrice');
    var ProductDiscount = document.getElementById('ProductDiscount');
    var Districts = document.getElementById('Districts');
    var Tahasils = document.getElementById('Tahasils');
    var villages = document.getElementById('villages');
    var PinCodeNumber = document.getElementById('PinCodeNumber');
    var ProductDesc = document.getElementById('ProductDesc');
    var addressCoordinates = document.getElementById('addressCoordinates');

    GEOFIRELOCATION = '';
    ProductCategory.value = '';
    ProductPrice.value = '';
    ProductDiscount.value = '';
    ProductDesc.value = '';
    ProductTitle.value = '';
    Quantity.value = '';
    Units.value = '';
    Districts.value = '';
    Tahasils.value = '';
    discountPrice.value = '';
    villages.value = '';
    PinCodeNumber.value = '';
    addressCoordinates.value = '';
    ArrayOfProducts = [];
    LAT_LNG = {};
    $("#ProductImagePreviews").html('');
    // renderProducts()
}


function renderProducts() {
    var SerialNumber = 0;

    console.log(userdoc, USERSAUTHDOCID);

    firebase.firestore().collection('ECommerce').where('ownerId', '==', USERSAUTHDOCID).limit(4).get().then((querySnapshot) => {
        $("#productList").html('');
        querySnapshot.forEach((doc) => {
            console.log(doc.data())
            const id = doc.id;
            ++SerialNumber;
            var ProductsImages = doc.data().image ? [doc.data().image] : doc.data().images;

            $("#productList").append(`
            <div class="col mb-1" id="${id}-parent" >
                <div class="card position-relative border-0 shadow-sm" style="width: 15rem; height: 100%;">
                    <div id="data_${id}" class="carousel slide" data-ride="carousel">
                        <ol class="carousel-indicators">
                            ${ProductsImages.map((img, index) => `
                                <li data-target="#data_${id}" data-slide-to="${index}" class="${index === 0 ? 'active' : ''}"></li>
                            `).join('')}
                        </ol>
                        <div class="carousel-inner">
                            ${ProductsImages.map((img, index) => `
                                <div class="carousel-item ${index === 0 ? 'active' : ''}" data-interval="${index === 0 ? '3000' : '1000'}">
                                    <img src="${img}" class="d-block w-100" style="width:100%; height: 150px; object-fit: cover;" alt="${index}">
                                </div>
                            `).join('')}
                        </div>
                    </div>
                    <div style="position: absolute; top: 5px; left: 10px;" >
                        <span class="badge bg-success p-2 rounded-3 text-white" >${doc.data().category}</span>
                    </div>
                    <div class="card-body p-1 m-1">
                        <div class="text-center" >
                            <h5 class="text-product-title" >${doc.data().title}</h5>
                        </div>
                        <div style="font-size: 13px;">
                            <div><strong>Actual Price : </strong> <span style="text-decoration: line-through;" >Rs. ${doc.data().price}</span></div>
                            <div><strong>Discounted Price : </strong> <span>Rs. ${doc.data().discountPrice}</span></div>
                            <div><strong>Discount : </strong> <span class="badge bg-danger rounded-3 text-white" >${doc.data().discount}% Off</span></div>
                        </div>
                    </div>
                    <div class="card-footer border-0 bg-transparent">
                        <button type="button" class="btn btn-sm btn-info float-right mr-2" data-toggle="modal" data-target=".bd-productupd-modal-lg" id="${id}" onclick="EditProductInfo('${id}')">
                            <i class="fas fa-pencil-alt"></i>
                        </button>
                    </div>
                </div>
            </div>        
            `);
        })
    })

};


function ClickToProducts() {
    localStorage.setItem("UserDocID", userdoc);
    window.location.href = './userProducts.html';
}


var UPDATEPRODUCTDOCID = '';

function EditProductInfo(id) {
    UPDATEPRODUCTDOCID = id;
    ArrayOfProducts = [];
    GEOFIRELOCATION = '';
    var discountPrice = document.getElementById('discountPriceUPD');
    var ProductCategory = document.getElementById('ProductCategoryUPD');
    var ProductTitle = document.getElementById('ProductTitleUPD');
    var Quantity = document.getElementById('QuantityUPD');
    var Units = document.getElementById('UnitsUPD');
    var ProductPrice = document.getElementById('ProductPriceUPD');
    var ProductDiscount = document.getElementById('ProductDiscountUPD');
    var Districts = document.getElementById('DistrictsUPD');
    var Tahasils = document.getElementById('TahasilsUPD');
    var villages = document.getElementById('villagesUPD');
    var PinCodeNumber = document.getElementById('PinCodeNumberUPD');
    var ProductDesc = document.getElementById('ProductDescUPD');
    var addressCoordinates = document.getElementById('addressCoordinatesUPD');

    console.log(document.getElementById("user_Full_Name").innerText);
    console.log(document.getElementById("user_contact").innerText);

    firebase.firestore().collection('ECommerce').doc(UPDATEPRODUCTDOCID).get().then((doc) => {
        if (!doc.exists) {
            console.log("No Data Found");
        } else {
            console.log(DistrictsARRAY)

            UNITS(doc.data().category, 'UnitsUPD')

            $("#TahasilsUPD").html(`<option value="" selected disabled>Choose Taluka</option>`);
            DistrictsARRAY.filter((dist) => {
                if (dist.district == doc.data().district) {
                    dist.subDistricts.forEach((subDis) => {
                        $("#TahasilsUPD").append(`<option value="${subDis.subDistrict}">${subDis.subDistrict}</option>`);
                    })
                }
            })

            $("#villagesUPD").html(`<option value="" selected disabled>Choose Village</option>`);
            DistrictsARRAY.filter((dist) => {
                if (dist.district == doc.data().district) {
                    dist.subDistricts.filter((subDis) => {
                        if (subDis.subDistrict === doc.data().tahsil) {
                            subDis.villages.forEach((village) => {
                                $("#villagesUPD").append(`
                                    <option value="${village}">${village}</option>
                                `);
                            })
                        }
                    })
                }
            })

        }
    })

    firebase.firestore().collection('ECommerce').doc(UPDATEPRODUCTDOCID).get().then((doc) => {
        if (!doc.exists) {
            console.log("No Data Found");
        } else {
            // console.log(DistrictsARRAY)

            ProductCategory.value = doc.data().category;
            ProductTitle.value = doc.data().title;
            Quantity.value = doc.data().quantity;
            Units.value = doc.data().unit;
            ProductPrice.value = doc.data().price;
            ProductDiscount.value = doc.data().discount;
            Districts.value = doc.data().district;
            Tahasils.value = doc.data().tahsil;
            villages.value = doc.data().village;
            PinCodeNumber.value = doc.data().pinCode;
            ProductDesc.value = doc.data().description;
            discountPrice.value = doc.data().discountPrice;
            LAT_LNG = {
                lat: Number(doc.data().latitude),
                lng: Number(doc.data().longitude)
            };
            GEOFIRELOCATION = doc.data().geoFireLocation || (Number(doc.data().latitude) + 90) * 180 + Number(doc.data().longitude);
            console.log(LAT_LNG)
            const latitudeDMS = convertDMS(doc.data().latitude);
            const longitudeDMS = convertDMS(doc.data().longitude);
            document.getElementById('addressCoordinatesUPD').value = `${latitudeDMS}N ${longitudeDMS}E`;

            mapCor(LAT_LNG, 'update');

            ArrayOfProducts = doc.data().image ? [doc.data().image] : doc.data().images;
            console.log(ArrayOfProducts)
            $("#ProductImagePreviewsUPD").html('');
            const renderImages = ArrayOfProducts.map((image, index) => {
                return `
                    <div class="filterItem" style="display: inline-block; margin-right: 10px;">
                        <div style="position: relative;text-align: end;">
                            <button type="button" class="btn btn-close btn-sm bg-transparent"  onclick="clickToRemoveImagesUpd(${index})">
                                <i class="fa-solid fa-xmark text-center p-1 text-danger"></i>
                            </button>
                        </div>
                        <img src="${image}"
                            alt="profile"
                            style="border-radius: 10px; width: 100px; height: 100px; object-fit: cover;"
                            class="img-fluid" />
                    </div>
                    `;
            }).join(' ');
            $("#ProductImagePreviewsUPD").append(`
                ${renderImages}
            `);
        }
    })

}


function clickToRemoveImagesUpd(index) {
    ArrayOfProducts.splice(index, 1);

    $("#ProductImagePreviewsUPD").html('');
    const renderImages = ArrayOfProducts.map((image, index) => {
        return `
            <div class="filterItem" style="display: inline-block; margin-right: 10px;">
                <div style="position: relative;text-align: end;">
                    <button type="button" class="btn btn-close btn-sm bg-transparent"  onclick="clickToRemoveImagesUpd(${index})">
                        <i class="fa-solid fa-xmark text-center p-1 text-danger"></i>
                    </button>
                </div>
                <img src="${image}"
                    alt="profile"
                    style="border-radius: 10px; width: 100px; height: 100px; object-fit: cover;"
                    class="img-fluid" />
            </div>
            `;
    }).join(' ');
    $("#ProductImagePreviewsUPD").append(`
        ${renderImages}
    `);
}

function discountOFF(id) {
    var DiscountValue = document.getElementById(`${id}`);
    var ProductPrice = document.getElementById("ProductPrice");

    if (ProductPrice.value !== '') {
        const DiscountedPrice = Number(ProductPrice.value) - Number(DiscountValue.value);
        const DiscountPercentage = (DiscountedPrice / Number(ProductPrice.value)) * 100;
        const roundedDiscountPercentage = DiscountPercentage.toFixed(2); // Rounds the percentage to 2 decimal places
        const roundedDiscountPercentageInteger = Math.round(roundedDiscountPercentage); // Rounds to the nearest integer
        document.getElementById('ProductDiscount').value = roundedDiscountPercentageInteger;
        console.log(roundedDiscountPercentageInteger + '%');
    } else {
        swal("Please enter the price of the product", "", "warning");
        DiscountValue.value = '';
    }
}

function discountOFFUPD(id) {
    var DiscountValue = document.getElementById(`${id}`);
    var ProductPrice = document.getElementById("ProductPriceUPD");

    if (ProductPrice.value !== '') {
        const DiscountedPrice = Number(ProductPrice.value) - Number(DiscountValue.value);
        const DiscountPercentage = (DiscountedPrice / Number(ProductPrice.value)) * 100;
        const roundedDiscountPercentage = DiscountPercentage.toFixed(2); // Rounds the percentage to 2 decimal places
        const roundedDiscountPercentageInteger = Math.round(roundedDiscountPercentage); // Rounds to the nearest integer
        document.getElementById('ProductDiscountUPD').value = roundedDiscountPercentageInteger;
        console.log(roundedDiscountPercentageInteger + '%');
    } else {
        swal("Please enter the price of the product", "", "warning");
        DiscountValue.value = '';
    }
}

function clickToRemoveImages(index) {
    ArrayOfProducts.splice(index, 1);
    $("#ProductImagePreviews").html('');
    const renderImages = ArrayOfProducts.map((image, index) => {
        return `
            <div class="filterItem" style="display: inline-block; margin-right: 10px;">
                <div style="position: relative;text-align: end;">
                    <button type="button" class="btn btn-close btn-sm bg-transparent" onclick="clickToRemoveImages(${index})">
                        <i class="fa-solid fa-xmark text-center p-1 text-danger"></i>
                    </button>
                </div>
                <img src="${image}"
                    alt="profile"
                    style="border-radius: 10px; width: 100px; height: 100px; object-fit: cover;"
                    class="img-fluid" />
            </div>
            `;
    }).join(' ');
    $("#ProductImagePreviews").append(`
        ${renderImages}
    `);

}

function ClickToUpdateProducts(id) {
    console.log(id);
    console.log(UPDATEPRODUCTDOCID);
    var ProductCategory = document.getElementById('ProductCategoryUPD');
    var ProductTitle = document.getElementById('ProductTitleUPD');
    var Quantity = document.getElementById('QuantityUPD');
    var Units = document.getElementById('UnitsUPD');
    var ProductPrice = document.getElementById('ProductPriceUPD');
    var ProductDiscount = document.getElementById('ProductDiscountUPD');
    var Districts = document.getElementById('DistrictsUPD');
    var Tahasils = document.getElementById('TahasilsUPD');
    var villages = document.getElementById('villagesUPD');
    var PinCodeNumber = document.getElementById('PinCodeNumberUPD');
    var ProductDesc = document.getElementById('ProductDescUPD');
    var discountPrice = document.getElementById('discountPriceUPD');
    var addressCoordinates = document.getElementById('addressCoordinatesUPD');

    console.log(discountPrice.value)

    if (
        ProductCategory.value !== '' &&
        ProductTitle.value !== '' &&
        Quantity.value !== '' &&
        Units.value !== '' &&
        ProductPrice.value !== '' &&
        ProductDiscount.value !== '' &&
        Districts.value !== '' &&
        Tahasils.value !== '' &&
        villages.value !== '' &&
        PinCodeNumber.value !== '' &&
        addressCoordinates.value !== '' &&
        ArrayOfProducts.length !== 0
    ) {

        $(".bd-productupd-modal-lg").modal('hide');
        document.getElementById(id).innerHTML = '<i class="fa-solid fa-spinner fa-spin fa-lg text-white"></i>';

        const KEYWORDS = createKeywords(ProductTitle.value);
        console.log(KEYWORDS)
        firebase.firestore().collection('ECommerce').doc(UPDATEPRODUCTDOCID).update({
            ownerId: USERSAUTHDOCID ? USERSAUTHDOCID : '',
            title: ProductTitle.value,
            category: ProductCategory.value,
            contactPersonName: document.getElementById("user_Full_Name").innerText,
            contactPersonNumber: document.getElementById("user_contact").innerText,
            description: ProductDesc.value,
            discount: Number(ProductDiscount.value),
            discountPrice: (discountPrice.value),
            nextPrice: Number(discountPrice.value),
            images: ArrayOfProducts,
            price: (ProductPrice.value),
            district: Districts.value,
            tahsil: Tahasils.value,
            village: villages.value,
            quantity: String(Quantity.value),
            shopID: SHOPINFO.id,
            shopName: SHOPINFO.name,
            keywords: KEYWORDS,
            unit: Units.value,
            pinCode: PinCodeNumber.value,
            geoFireLocation: GEOFIRELOCATION,
            latitude: String(LAT_LNG.lat),
            longitude: String(LAT_LNG.lng),

        }).then(() => {
            swal("Successfully", "Data Uploaded Successfully...!", "success").then(() => {

                GEOFIRELOCATION = '';
                ProductCategory.value = '';
                ProductPrice.value = '';
                ProductDiscount.value = '';
                discountPrice.value = ''
                ProductDesc.value = '';
                ProductTitle.value = '';
                Quantity.value = '';
                Units.value = '';
                Districts.value = '';
                Tahasils.value = '';
                villages.value = '';
                PinCodeNumber.value = '';
                addressCoordinates.value = '';
                ArrayOfProducts = [];
                LAT_LNG = {};
                $("#ProductImagePreviewsUPD").html('');
                renderProducts()
                document.getElementById(id).innerHTML = 'Update';

                document.querySelectorAll('.modal-backdrop').forEach(function (element) {
                    element.classList.remove('modal-backdrop');
                });

            })
        })



    } else {
        if (personName.value === '') {
            swal("please Fill Person Name")
        }
        if (personNumber.value === '') {
            swal("please Fill ProductCategory")
        }
        if (ProductCategory.value === '') {
            swal("please Fill ProductCategory")
        }
        if (Quantity.value === '') {
            swal("please Fill Quantity")
        }
        if (Units.value === '') {
            swal("please Fill Units")
        }
        if (ProductPrice.value === '') {
            swal("please Fill ProductPrice")
        }
        if (ProductDiscount.value === '') {
            swal("please Fill ProductDiscount")
        }
        if (Districts.value === '') {
            swal("please Fill Districts")
        }
        if (Tahasils.value === '') {
            swal("please Fill Tahasils")
        }
        if (villages.value === '') {
            swal("please Fill villages")
        }
        if (PinCodeNumber.value === '') {
            swal("please Fill PinCodeNumber")
        }
        if (addressCoordinates.value === '') {
            swal("please Fill addressCoordinates")
        }
        if (ArrayOfProducts.length === 0) {
            swal("please Upload Product Images")
        }
    }


}

function clickToClearTheUpdateProductInfo() {

    var ProductCategory = document.getElementById('ProductCategoryUPD');
    var ProductTitle = document.getElementById('ProductTitleUPD');
    var Quantity = document.getElementById('QuantityUPD');
    var Units = document.getElementById('UnitsUPD');
    var ProductPrice = document.getElementById('ProductPriceUPD');
    var ProductDiscount = document.getElementById('ProductDiscountUPD');
    var Districts = document.getElementById('DistrictsUPD');
    var Tahasils = document.getElementById('TahasilsUPD');
    var villages = document.getElementById('villagesUPD');
    var PinCodeNumber = document.getElementById('PinCodeNumberUPD');
    var ProductDesc = document.getElementById('ProductDescUPD');
    var discountPrice = document.getElementById('discountPriceUPD');
    var addressCoordinates = document.getElementById('addressCoordinatesUPD');

    GEOFIRELOCATION = '';
    ProductCategory.value = '';
    ProductPrice.value = '';
    ProductDiscount.value = '';
    discountPrice.value = ''
    ProductDesc.value = '';
    ProductTitle.value = '';
    Quantity.value = '';
    Units.value = '';
    Districts.value = '';
    Tahasils.value = '';
    villages.value = '';
    PinCodeNumber.value = '';
    addressCoordinates.value = '';
    ArrayOfProducts = [];
    LAT_LNG = {};
    $("#ProductImagePreviewsUPD").html('');
    // renderProducts()
}


function DeleteProduct(id) {
    swal({
        title: "Are you sure?",
        text: "Do you want to Delete this data",
        icon: "warning",
        buttons: !0,
        dangerMode: !0
    }).then(n => {
        n && firebase.firestore().collection("ECommerce").doc(id).delete().then(function () {

            document.getElementById(`${id}-parent`).remove();
            swal("Successfull", "Document Deleted ", "success")
        }).catch(function (e) {
            console.error("Error removing document: ", e)
        })
    })
}


function renderShopDetails() {
    firebase.firestore().collection('Shops').where('userDocID', '==', USERSAUTHDOCID).get().then((querySnapshot) => {
        document.getElementById('LoadingCircle1').style.display = 'none';
        document.getElementById('Shop_Logo').classList.remove('d-none');
        if (querySnapshot.size === 0) {
            document.getElementById('renderShopDetailsCard').classList.add('d-none');
        } else {
            querySnapshot.forEach((doc) => {
                SHOPINFO.name = doc.data().shopName;
                SHOPINFO.id = doc.id;
                console.log(SHOPINFO)
                document.getElementById('Shop_Logo').src = doc.data().shopLogo;
                $("#renderShopDetails").append(`
                    <div class="text-start">
                        <strong> Shop Name : </strong><p>${doc.data().shopName}</p>
                        <strong> Shop Founder : </strong><p> ${doc.data().Foundername || doc.data().founderName} </p>
                        <strong> Description : </strong>
                        <p class="truncate-text">${doc.data().description} </p>
                        <strong style="font-size: 12px;"> Shop URL : </strong> <br><a style="font-size: 12px;" href="https://store.hellokrushi.com?shop_id=${doc.id}" target="_blank" style="font-size: 10px;" >https://store.hellokrushi.com/?shop_id=${doc.id} </a>

                        <button type="button" class="btn btn-dark btn-sm shadow-sm" id="CopyUrlPath" style="border-radius: 10px; font-size:10px;" onclick="clickToCopyURL( this.id, 'https://store.hellokrushi.com/?shop_id=${doc.id}' )">
                            <i class="fa fa-copy fa-sm mx-1" ></i> Copy
                        </button>
                        <br><strong style="font-size: 12px;" > Edit Shop URL : </strong> <br><a style="font-size: 12px;" href="https://update-hello-krushi.web.app/?editId=${doc.data().editUniqueId}" target="_blank" style="font-size: 10px;" >https://update-hello-krushi.web.app/?editId=${doc.data().editUniqueId} </a>
                        <button type="button" class="btn btn-dark btn-sm shadow-sm" id="CopyUrlPath1" style="border-radius: 10px; font-size:10px;" onclick="clickToCopyURL( this.id, 'https://update-hello-krushi.web.app/?editId=${doc.data().editUniqueId}' )">
                            <i class="fa fa-copy fa-sm mx-1" ></i> Copy
                        </button>
                    </div>
                `);
                console.log(SHOPINFO);
            });
        }
    }).then(() => {
        console.log(SHOPINFO);
    })
};

function clickToCopyURL(id, URLPATH) {
    console.log(URLPATH);
    document.getElementById(id).innerHTML = '<i class="fa fa-check fa-sm mx-1" ></i> Copied';

    setTimeout(() => {
        navigator.clipboard.writeText(URLPATH)
        document.getElementById(id).innerHTML = '<i class="fa fa-copy fa-sm mx-1" ></i> Copy';
    }, 1000)
}



