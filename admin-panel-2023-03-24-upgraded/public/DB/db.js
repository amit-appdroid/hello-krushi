//  console.log(firebase.firestore())

// var divNames = [];
// var districtNames = [];
// var talukaNames = [];
// var villageNames = [];

//  var docRefSB = firebase.firestore().collection('SaatBara');
//  let search_Div = document.getElementById("searchDiv")
//  // Find every item inside the dropdown
// var items = document.getElementsByClassName("dropdown-item");

// // Remove DivDropdown() function

// // Replace $("#dropdown_coins").dropdown('toggle') with $(".dropdown-menu").toggleClass("show")
// $('#dropdown_coins').on('click', '.dropdown-item', function (e) {
//     document.getElementById('dropdown_coins').innerText = `${e.target.value}`;
//     $(".dropdown-menu").toggleClass("show");
//     document.getElementById('District_Drop_Down').disabled = false;
//     distDropdown(e.target.id);
//     ApplyFilter(e.target.id);
// });

// // Repeat the change for other dropdown elements
// // Example:
// $('#District_Drop_Down').on('click', '.dropdown-item', function (e) {
//     document.getElementById('District_Drop_Down').innerText = `${e.target.value}`;
//     $(".dropdown-menu").toggleClass("show");
//     document.getElementById('Tahasil').disabled = false;
//     talukaDropdown(e.target.id);
//     ApplyFilter(e.target.id, e.target.id);
// });

//  //Find every item inside the dropdown
//  var items = document.getElementsByClassName("dropdown-item")
//  function DivDropdown() {
//      docRefSB.get().then((querySnapshot) => {
//          querySnapshot.forEach((doc) => {
//              divID = doc.id
//              divNames.push({ name : doc.data().name , id : doc.id})
//          })
//      }).then(() => {
//          console.log(divNames)
//          let contents = []
//          divNames.forEach((data)=>{
//              contents.push(`<input type="button" class="dropdown-item" type="button" id="${data.id}" value="${data.name}"/>`)
//          });
//          $('#dropdown_coins').append(contents.join(""));
//          $('#dropdown_coins').on('click', '.dropdown-item', function (e) {
//              document.getElementById('dropdown_coins').innerText = `${e.target.value}`
//              $("#dropdown_coins").dropdown('toggle');
//              document.getElementById('District_Drop_Down').disabled = false
//              distDropdown(e.target.id)
//              ApplyFilter(e.target.id)
//          })
//      })
//  }
//  DivDropdown()

//  function distDropdown(dist) {
//      console.log(dist);
//      docRefSB = docRefSB.doc(dist)
//      docRefSB.collection('District').get().then((querySnapshot) => {
//          querySnapshot.forEach((doc) => {
//              districtNames.push({name : doc.data().name, id : doc.id})

//          })
//      }).then(() => {
//          console.log(districtNames)
//          let contents = []
//          districtNames.forEach((data)=>{
//              contents.push(`<input type="button" class="dropdown-item" type="button" id="${data.id}" value="${data.name}"/>`)
//          })
//          $('#District_Drop_Down').append(contents.join(""))
//          $('#District_Drop_Down').on('click', '.dropdown-item', function (e) {
//              console.log(e.target.id)
//              console.log(e.target.value)
//              document.getElementById('District_Drop_Down').innerText = `${e.target.value}`
//              $("#District_Drop_Down").dropdown('toggle');
//              document.getElementById('Tahasil').disabled = false
//              talukaDropdown(e.target.id)
//              ApplyFilter(e.target.id,e.target.id)
//          })
//      })

//  }


//  function talukaDropdown(taluka) {
//      docRefSB = docRefSB.collection('District').doc(taluka)
//      docRefSB.collection('Talukas').get().then((querySnapshot) => {
//          querySnapshot.forEach((doc) => {
//              talukaNames.push({name : doc.data().dtname, id : doc.id})
//          })
//      }).then(() => {
//          let contents = []
//          talukaNames.forEach((data)=>{
//              contents.push(`<input type="button" class="dropdown-item" type="button" id="${data.id}" value="${data.name}"/>`)
//          })

//          $('#Tahasil').append(contents.join(""))
//          $('#Tahasil').on('click', '.dropdown-item', function (e) {
//              document.getElementById('Tahasil').innerText = `${e.target.value}`
//              $("#Tahasil").dropdown('toggle');
//              document.getElementById('village').disabled = false
//              villageDropdown(e.target.id)
//              ApplyFilter(e.target.id,e.target.id,e.target.id)
//          })
//      })

//  }

//  function villageDropdown(village) {
//      docRefSB = docRefSB.collection('Talukas').doc(village)
//      docRefSB.collection('Villages').get().then((querySnapshot) => {
//          querySnapshot.forEach((doc) => {
//              villageNames.push({name : doc.data().village_name, id : doc.id})
//          })
//      }).then(() => {
//          console.log(villageNames)
//          let contents = []
//          villageNames.forEach((data)=>{
//              contents.push(`<input type="button" class="dropdown-item" type="button" id="${data.id}" value="${data.name}"/>`)
//          })
//          $('#village').append(contents.join(""))
//          $('#village').on('click', '.dropdown-item', function (e) {
//              document.getElementById('village').innerText = `${e.target.value}`
//              $("#village").dropdown('toggle');
//              ApplyFilter(e.target.id,e.target.id,e.target.id,e.target.id)
//          })
//      })
//  }

//  function ApplyFilter(div,dist,talu,vill) {
//      let length = items.length
//      console.log(div,dist,talu,vill)
//     //  let collection = []
//     //  let hidden = 0
//     //  for (let i = 0; i < length; i++) {
//     //      if (items[i].value.toLowerCase().startsWith(word)) {
//     //          $(items[i]).show()
//     //      }
//     //      else {
//     //          $(items[i]).hide()
//     //          hidden++;
//     //      }
//     //  }
//  }




var db = firebase.firestore();
var tempCollection = [];
var ActualUserData = [];


var query;
var lastVisible = null;
var tempCollection = [];
var tempIndex = 0;
var actualData = [];


var distCat;
var userCatOnly = []
var userCat_Crop = []

var Selected_Vibhag;
var Selected_Dist;
var Selected_Taluk;
var Selected_Village;
var Sheti_userID = [];


// function findCommonValues(array1, array2) {
//     const commonValues = [];
//     for (let i = 0; i < array1.length; i++) {
//         if (array2.includes(array1[i])) {
//             commonValues.push(array1[i]);
//         }
//     }
//     return commonValues;
// }

// var handleToFilter = () => {

//     // Create an object to store the selected items
//     var selectedItems = {
//         dist: Selected_Dist,
//         taluk: Selected_Taluk,
//         village: Selected_Village,
//         user_uid: Sheti_userID,
//         userType: Prefession
//     };
//     var selectedCat = {
//         cropMainCat: Main_Cat,
//         crop: Sub_Cat
//     }

//     userCatOnly = []
//     var querySheti = db.collection('Sheti')


//     // Get a reference to the 'Userinfo' collection
//     var query = db.collection('Userinfo');
//     // Create an empty array to store the results
//     tempCollection = [];


//     // if(selectedItems.Prefession){

//     // }

//     // Check the selected items and construct the query accordingly
//     if (selectedItems.dist && selectedItems.taluk && selectedItems.village && selectedItems.userType) {
//         console.log("district , tahsil , village and usertype")
//         query = query.where('district', '==', selectedItems.dist)
//             .where('tahsil', '==', selectedItems.taluk)
//             .where('village', '==', selectedItems.village)
//             .where('userType', '==', selectedItems.userType)

//     }
//     else if (selectedItems.dist && selectedItems.taluk && selectedItems.village) {
//         query = query.where('district', '==', selectedItems.dist)
//             .where('tahsil', '==', selectedItems.taluk)
//             .where('village', '==', selectedItems.village)


//     }
//     else if (selectedItems.dist && selectedItems.taluk && selectedItems.userType) {
//         console.log("district , tahsil and usertype")
//         query = query.where('district', '==', selectedItems.dist)
//             .where('tahsil', '==', selectedItems.taluk)
//             .where('userType', '==', selectedItems.userType)

//     }
//     else if (selectedItems.dist && selectedItems.taluk) {
//         query = query.where('district', '==', selectedItems.dist)
//             .where('tahsil', '==', selectedItems.taluk)

//     }
//     else if (selectedItems.dist && selectedItems.userType) {
//         console.log("district and usertype")
//         query = query.where('district', '==', selectedItems.dist)
//             .where('userType', '==', selectedItems.userType)

//     }
//     else if (selectedItems.dist) {
//         query = query.where('district', '==', selectedItems.dist)

//     }
//     else if (selectedItems.userType) {
//         console.log(selectedItems.userType)
//         query = query.where('userType', '==', selectedItems.userType)
//     }
//     else if (selectedCat.cropMainCat && selectedCat.crop) {
//         alert("crop")
//         // var userCat_Crop = []
//         querySheti = querySheti.where('cropMainCat', '==', selectedCat.cropMainCat)
//                             .where('crop', '==', selectedCat.crop)
//         querySheti.get().then((querySnapshot) => {
//             querySnapshot.forEach((doc) => {
//                 userCatOnly.push(doc.data().userId);
//             })
//         }).then(() => {
//             console.log(userCatOnly.length)
//             console.log(userCatOnly)
//             // const getCommonElements = ActualUserData.filter((element) => {
//             //     return userCat_Crop.includes(element);
//             // })
//             // console.log("user", getCommonElements.length, getCommonElements)
//         })

//     }
//     else if (selectedCat.cropMainCat) {
//         alert('name')
//         // var userCatOnly = [];
//         querySheti = querySheti.where('cropMainCat', '==', selectedCat.cropMainCat);
//         querySheti.get().then((querySnapshot) => {
//             querySnapshot.forEach((doc) => {
//                 userCatOnly.push(doc.data().userId);
//             });
//         }).then(() => {
//             console.log("userCatOnly:", userCatOnly.length, userCatOnly);
//             // var commonElements = ActualUserData.filter((element) => {
//             //     return userCatOnly.includes(element)
//             // });
//             // console.log("Common elements:", commonElements);
//         }).catch((error) => {
//             console.log("Error:", error);
//         });
//     }


//     // Execute the query

//     if (selectedItems.dist || selectedItems.taluk || selectedItems.village || selectedItems.userType) {
//         tempCollection = []
//         query.get()
//             .then((querySnapshot) => {
//                 querySnapshot.forEach((doc) => {
//                     tempCollection.push(doc.id);
//                 });
//             })
//             .then(() => {
//                 // Perform actions after the query is completed, like hiding a modal
//                 $('#exampleModal').modal('hide');
//                 $("#userCount").html(tempCollection.length)
//                 console.log(tempCollection.length);
//             });
//     } else {
//         console.log("you're selected with cat")
//         tempCollection = []
//         query = db.collection('Userinfo');
//         query.get()
//             .then((querySnapshot) => {
//                 querySnapshot.forEach((doc) => {
//                     tempCollection.push(doc.id)
//                 });
//             })
//             .then(() => {
//                 // Perform actions after the query is completed, like hiding a modal
//                 $('#exampleModal').modal('hide');

//                 const result = findCommonValues(userCatOnly, tempCollection);
//                 console.log(result); // Output: [4, 5]
//                 console.log("user", result.length, result)
//                 $("#userCount").html(result.length)
//             });
//     }

// };

// var handleToFilter = async () => {
//     var selectedItems = {
//         dist: Selected_Dist,
//         taluk: Selected_Taluk,
//         village: Selected_Village,
//         user_uid: Sheti_userID,
//         userType: Prefession
//     };

//     var selectedCat = {
//         cropMainCat: Main_Cat,
//         crop: Sub_Cat
//     };

//     userCatOnly = [];
//     var querySheti = db.collection('Sheti');
//     var query = db.collection('Userinfo');
//     tempCollection = [];
//     if (selectedItems.dist && selectedItems.taluk && selectedItems.village && selectedItems.userType) {
//         console.log("district , tahsil , village and usertype")
//         query = query.where('district', '==', selectedItems.dist)
//             .where('tahsil', '==', selectedItems.taluk)
//             .where('village', '==', selectedItems.village)
//             .where('userType', '==', selectedItems.userType)

//     }
//     else if (selectedItems.dist && selectedItems.taluk && selectedItems.village) {
//         console.log("district , tahsil and village")
//         query = query.where('district', '==', selectedItems.dist)
//             .where('tahsil', '==', selectedItems.taluk)
//             .where('village', '==', selectedItems.village)


//     }
//     else if (selectedItems.dist && selectedItems.taluk && selectedItems.userType) {
//         console.log("district , tahsil and usertype")
//         query = query.where('district', '==', selectedItems.dist)
//             .where('tahsil', '==', selectedItems.taluk)
//             .where('userType', '==', selectedItems.userType)

//     }
//     else if (selectedItems.dist && selectedItems.taluk) {
//         console.log("district , tahsil")
//         query = query.where('district', '==', selectedItems.dist)
//             .where('tahsil', '==', selectedItems.taluk)

//     }
//     else if (selectedItems.dist && selectedItems.userType) {
//         console.log("district and usertype")
//         query = query.where('district', '==', selectedItems.dist)
//             .where('userType', '==', selectedItems.userType)

//     }
//     else if (selectedItems.dist) {
//         console.log("only Dist")
//         query = query.where('district', '==', selectedItems.dist);
//     }
//     else if (selectedItems.userType) {
//         console.log("only userType")
//         query = query.where('userType', '==', selectedItems.userType);
//     }

//     else if (selectedCat.cropMainCat && selectedCat.crop) {
//         console.log("Crop")
//         querySheti = querySheti.where('cropMainCat', '==', selectedCat.cropMainCat)
//             .where('crop', '==', selectedCat.crop);

//         const querySnapshot = await querySheti.get();
//         querySnapshot.forEach((doc) => {
//             userCatOnly.push(`${doc.data().userId}`);
//         });
//     } else if (selectedCat.cropMainCat) {
//         console.log("MainCat")
//         querySheti = querySheti.where('cropMainCat', '==', selectedCat.cropMainCat);

//         const querySnapshot = await querySheti.get();
//         querySnapshot.forEach((doc) => {
//             userCatOnly.push(`${doc.data().userId}`);
//         });
//     }

//     if (selectedItems.dist || selectedItems.taluk || selectedItems.village || selectedItems.userType) {
//         if (selectedCat.cropMainCat && selectedCat.crop) {
//             console.log("Crop and Areas")
//             querySheti = querySheti.where('cropMainCat', '==', selectedCat.cropMainCat)
//                 .where('crop', '==', selectedCat.crop);

//             const querySnapshot = await querySheti.get();
//             querySnapshot.forEach((doc) => {
//                 query.where('userID', '==', doc.data().userId).get().then((querySnapshot) => {
//                     querySnapshot.forEach((data) => {
//                         userCatOnly.push(`${data.data().userID}`);
//                     })
//                 })
//             })
//             console.log(userCatOnly.length)
//             const result = [...new Set(userCatOnly)]
//             console.log("Unique result length:", result.length);
//             console.log("Unique result:", result);
//             $('#exampleModal').modal('hide');
//             $("#userCount").html(result.length);

//         } else if (selectedCat.cropMainCat) {
//             console.log("MainCat and Areas")

//             if (selectedItems.dist) {
//                 alert("dist")
//                 query = db.collection('Userinfo').where('district', '==', selectedItems.dist)
//             } else if (selectedItems.dist && selectedItems.taluk) {
//                 query = db.collection('Userinfo').where('district', '==', selectedItems.dist)
//                     .where('tahsil', '==', selectedItems.taluk)
//             }

//             querySheti = querySheti.where('cropMainCat', '==', selectedCat.cropMainCat);
//             querySheti.get().then((querySnapshot) => {
//                 querySnapshot.forEach((doc) => {
//                     query.where('userID', '==', doc.data().userId).get().then((querySnapshot) => {
//                         querySnapshot.forEach((data) => {
//                             userCatOnly.push(data.data().userID);
//                         })
//                     })
//                 })

//             })
//             console.log(userCatOnly.length)
//             const result = [...new Set(userCatOnly)]
//             console.log("Unique result length:", result.length);
//             console.log("Unique result:", result);
//             $('#exampleModal').modal('hide');
//             $("#userCount").html(result.length);
//         }
//     }
//     else {
//         if (selectedCat.crop || selectedCat.cropMainCat) {
//             console.log("only cat and crop")
//             console.log(userCatOnly.length)
//             const result = [...new Set(userCatOnly)]
//             console.log("Unique result length:", result.length);
//             console.log("Unique result:", result);
//             $('#exampleModal').modal('hide');
//             $("#userCount").html(result.length);
//         } else {
//             console.log("only dtvT")
//             const querySnapshot = await query.get();
//             querySnapshot.forEach((doc) => {
//                 tempCollection.push(doc.id);
//             });
//             console.log(tempCollection)
//             $('#exampleModal').modal('hide');
//             $("#userCount").html(tempCollection.length);
//             console.log(tempCollection.length);
//         }

//     }

// };

var distItems = document.getElementById('distItems')
var mandalItems = document.getElementById('mandalItems')
var villItems = document.getElementById('villItems')
var divNames = [];
var districtNames = [];
var talukaNames = [];
var villageNames = [];


var docRefSB = db.collection('SaatBara');
let search_Div = document.getElementById("searchDiv")

//Find every item inside the dropdown
var items = document.getElementsByClassName("dropdown-item")
function DivDropdown() {
    docRefSB.get().then((querySnapshot) => {
        querySnapshot.forEach((doc) => {
            divID = doc.id
            divNames.push({ name: doc.data().name, id: doc.id })
        })
    }).then(() => {
        console.log(divNames)
        let contents = []
        divNames.forEach((data) => {
            contents.push(`<input type="button" class="dropdown-item" type="button" id="${data.id}" value="${data.name}"/>`)
        });
        $('#divItems').append(contents.join(""));
        $('#divItems').on('click', '.dropdown-item', function (e) {
            document.getElementById('dropdown_Div').innerText = `${e.target.value}`
            $("#dropdown_Div").dropdown('toggle');
            document.getElementById('dropdown_Dist').disabled = false
            distDropdown(e.target.id)
            Selected_Vibhag = e.target.value
        })
    })
}
DivDropdown()

function distDropdown(dist) {
    console.log(dist);
    docRefSB = docRefSB.doc(dist)
    docRefSB.collection('District').get().then((querySnapshot) => {
        querySnapshot.forEach((doc) => {
            districtNames.push({ name: doc.data().name, id: doc.id })

        })
    }).then(() => {
        console.log(districtNames)
        let contents = []
        districtNames.forEach((data) => {
            contents.push(`<input type="button" class="dropdown-item" type="button" id="${data.id}" value="${data.name}"/>`)
        })
        $('#distItems').append(contents.join(""))
        $('#distItems').on('click', '.dropdown-item', function (e) {
            document.getElementById('dropdown_Dist').innerText = `${e.target.value}`
            $("#dropdown_Dist").dropdown('toggle');
            document.getElementById('dropdown_Mandal').disabled = false
            talukaDropdown(e.target.id)
            Selected_Dist = e.target.value
        })
    })

}


function talukaDropdown(taluka) {
    docRefSB = docRefSB.collection('District').doc(taluka)
    docRefSB.collection('Talukas').get().then((querySnapshot) => {
        querySnapshot.forEach((doc) => {
            talukaNames.push({ name: doc.data().dtname, id: doc.id })
        })
    }).then(() => {
        console.log(talukaNames)
        let contents = []
        talukaNames.forEach((data) => {
            contents.push(`<input type="button" class="dropdown-item" type="button" id="${data.id}" value="${data.name}"/>`)
        })

        $('#mandalItems').append(contents.join(""))
        $('#mandalItems').on('click', '.dropdown-item', function (e) {
            console.log(e.target.value)
            document.getElementById('dropdown_Mandal').innerText = `${e.target.value}`
            $("#dropdown_Mandal").dropdown('toggle');
            document.getElementById('dropdown_Vill').disabled = false
            villageDropdown(e.target.id)
            Selected_Taluk = e.target.value
        })
    })

}

function villageDropdown(village) {
    docRefSB = docRefSB.collection('Talukas').doc(village)
    docRefSB.collection('Villages').get().then((querySnapshot) => {
        querySnapshot.forEach((doc) => {
            villageNames.push({ name: doc.data().village_name, id: doc.id })
        })
    }).then(() => {
        console.log(villageNames)
        let contents = []
        villageNames.forEach((data) => {
            contents.push(`<input type="button" class="dropdown-item" type="button" id="${data.id}" value="${data.name}"/>`)
        })
        $('#villItems').append(contents.join(""))
        $('#villItems').on('click', '.dropdown-item', function (e) {
            document.getElementById('dropdown_Vill').innerText = `${e.target.value}`
            $("#dropdown_Vill").dropdown('toggle');
            Selected_Village = e.target.value
        })
    })
}

var docRefSheti = firebase.firestore().collection('ShetiPik')
var MainCategory = []
var SubCategory = []
var Main_Cat;
var Sub_Cat;
function CategoryDropdown() {
    docRefSheti.get().then((querySnapshot) => {
        querySnapshot.forEach((doc) => {
            MainCategory.push({ mainCatName: doc.data().mainCatName, id: doc.id })
        })
    }).then(() => {
        let contents = []
        MainCategory.forEach((data) => {
            contents.push(`<input type="button" class="dropdown-item" type="button" id="${data.id}" value="${data.mainCatName}"/>`)
        })
        $('#Category_menuItems').append(contents.join(""))
        $('#Category_menuItems').on('click', '.dropdown-item', function (e) {
            document.getElementById('Category_Drop_Down').innerText = `${e.target.value}`
            $("#Category_Drop_Down").dropdown('toggle');
            document.getElementById('Crop_Drop_Down').disabled = false
            SubDropdown(e.target.id)
            Main_Cat = e.target.value
        })
    })
}
CategoryDropdown()

function SubDropdown(value) {
    docRefSheti.doc(value).collection('SubCat').get().then((querySnapshot) => {
        querySnapshot.forEach((doc) => {
            SubCategory.push({ pik: doc.data().pikName, id: doc.id })
        })
    }).then(() => {
        console.log(SubCategory)
        let contents = []
        SubCategory.forEach((data) => {
            contents.push(`<input type="button" class="dropdown-item" type="button" id="${data.id}" value="${data.pik}"/>`)
        })
        $('#Crop_Drop_Down_menuItems').append(contents.join(""))
        $('#Crop_Drop_Down_menuItems').on('click', '.dropdown-item', function (e) {
            document.getElementById('Crop_Drop_Down').innerText = `${e.target.value}`
            $("#Crop_Drop_Down").dropdown('toggle');
            Sub_Cat = e.target.value
        })
    })
}

var Prefession;

$("#Profession_menuItems").on('click', '.dropdown-item', function (e) {
    document.getElementById('Profession_Drop_Down').innerText = `${e.target.value}`
    $("#Profession_Drop_Down").dropdown('toggle');
    Prefession = e.target.value
    console.log(Prefession)
})

// function CatSheti() {
//     // Create an object to store the selected items
//     var selectedCat = {
//         cropMainCat: Main_Cat,
//         crop: Sub_Cat
//     }
//     var querySheti = db.collection('Sheti')

//     if (selectedCat.cropMainCat && selectedCat.crop) {
//         alert("both")
//         querySheti = querySheti.where('cropMainCat', '==', selectedCat.cropMainCat)
//             .where('crop', '==', selectedCat.crop)
//         querySheti.get().then((querySnapshot) => {
//             querySnapshot.forEach((doc) => {
//                 userCat_Crop.push([`${doc.id}`])
//             })
//         }).then(() => {
//             handleToFilter(userCat_Crop)
//             console.log(userCat_Crop.length)
//             console.log(userCat_Crop)
//         })
//     }
//     else if (selectedCat.cropMainCat) {
//         alert('name')
//         querySheti = querySheti.where('cropMainCat', '==', selectedCat.cropMainCat)
//         querySheti.get().then((querySnapshot) => {
//             querySnapshot.forEach((doc) => {
//                 userCatOnly.push([`${doc.id}`])
//             })
//         }).then(() => {
//             handleToFilter(userCatOnly)
//             console.log(userCatOnly.length)
//             console.log(userCatOnly)
//         })
//     }
// }


// function Acty() {
//     db.collection('Sheti').where('cropMainCat', '==', "फळे").get().then((querySnapshot) => {
//         querySnapshot.forEach((doc) => {
//             db.collection('Userinfo').where('userID', '==', doc.data().userId).get().then((querySnapshot) => {
//                 querySnapshot.forEach((e) => {
//                     ActualUserData.push(e.data().district)
//                     // console.log(e.data().userID)
//                 })
//             })
//         })
//         console.log(ActualUserData.length)

//         $("#userCount").html(ActualUserData.length)
//     })
// }
// Acty()

var index = 0
var querySheti;
var query;
var userCatOnly;
var handleToFilter = async () => {
    var selectedItems = {
        dist: Selected_Dist,
        taluk: Selected_Taluk,
        village: Selected_Village,
        user_uid: Sheti_userID,
        userType: Prefession
    };

    var selectedCat = {
        cropMainCat: Main_Cat,
        crop: Sub_Cat
    };

    querySheti = db.collection('Sheti');
    query = db.collection('Userinfo');
    tempCollection = [];

    if (selectedCat.cropMainCat || selectedCat.crop) {
        alert("CAt and CROP");
        if (selectedItems.dist && selectedItems.taluk && selectedItems.village && selectedItems.userType) {
            console.log("dist taluk village usertype")
            query = query.where('district', '==', selectedItems.dist)
                .where('tahsil', '==', selectedItems.taluk)
                .where('village', '==', selectedItems.village)
                .where('userType', '==', selectedItems.userType);
        }
        else if (selectedItems.dist && selectedItems.taluk && selectedItems.village) {
            console.log("dist taluk village")
            query = query.where('district', '==', selectedItems.dist)
                .where('tahsil', '==', selectedItems.taluk)
                .where('village', '==', selectedItems.village);
        }
        else if (selectedItems.dist && selectedItems.taluk && selectedItems.userType) {
            console.log("dist taluk usertype")
            query = query.where('district', '==', selectedItems.dist)
                .where('tahsil', '==', selectedItems.taluk)
                .where('userType', '==', selectedItems.userType);
        }
        else if (selectedItems.dist && selectedItems.taluk) {
            console.log("dist taluk")
            query = query.where('district', '==', selectedItems.dist)
                .where('tahsil', '==', selectedItems.taluk);
        }
        else if (selectedItems.dist && selectedItems.userType) {
            console.log("district and prof")
            query = query.where('district', '==', selectedItems.dist)
                .where('userType', '==', selectedItems.userType);
        }
        else if (selectedItems.dist) {
            console.log("district")
            query = query.where('district', '==', selectedItems.dist);
        }
        else if (selectedItems.userType) {
            console.log("userType")
            query = query.where('userType', '==', selectedItems.userType);

        } else {
            query = db.collection('Userinfo')
        }
        if (selectedCat.cropMainCat && selectedCat.crop) {
            alert('only crop')
            const promises = [];
            querySheti.where('crop', '==', selectedCat.crop).get().then((querySnapshot) => {
                querySnapshot.forEach((doc) => {
                    const promise = query.where('userID', '==', doc.data().userId).get().then((querySnapshot) => {
                        const userCatData = [];
                        querySnapshot.forEach((data) => {
                            userCatData.push(data.id);
                        });
                        return userCatData;
                    });
                    promises.push(promise);
                });

                return Promise.all(promises);
            }).then((userCatOnlyArray) => {
                const userCatOnly = userCatOnlyArray.flat()
                const result = [...new Set(userCatOnly)]
                console.log(result.length, result);
                $("#userCount").html(result.length)
                $("#exampleModal").modal('hide')
            }).catch((error) => {
                console.error('Error getting data:', error);
            });
        }
        else if (selectedCat.cropMainCat) {
            alert("only cat")
            const promises = [];
            querySheti.where('cropMainCat', '==', selectedCat.cropMainCat).get().then((querySnapshot) => {
                querySnapshot.forEach((doc) => {
                    const promise = query.where('userID', '==', doc.data().userId).get().then((querySnapshot) => {
                        const userCatData = [];
                        querySnapshot.forEach((data) => {
                            userCatData.push(data.id);
                        });
                        return userCatData;
                    });
                    promises.push(promise);
                });

                return Promise.all(promises);
            }).then((userCatOnlyArray) => {
                const userCatOnly = userCatOnlyArray.flat();
                const result = [...new Set(userCatOnly)]
                console.log(result.length, result);
                $("#userCount").html(result.length)
                $("#exampleModal").modal('hide')
            }).catch((error) => {
                console.error('Error getting data:', error);
            });
        }
    } else {
        alert("DTVT")
        if (selectedItems.dist && selectedItems.taluk && selectedItems.village && selectedItems.userType) {
            console.log("dist taluk village usertype")
            query = query.where('district', '==', selectedItems.dist)
                .where('tahsil', '==', selectedItems.taluk)
                .where('village', '==', selectedItems.village)
                .where('userType', '==', selectedItems.userType);
        }
        else if (selectedItems.dist && selectedItems.taluk && selectedItems.village) {
            console.log("dist taluk village")
            query = query.where('district', '==', selectedItems.dist)
                .where('tahsil', '==', selectedItems.taluk)
                .where('village', '==', selectedItems.village);
        }
        else if (selectedItems.dist && selectedItems.taluk && selectedItems.userType) {
            console.log("dist taluk usertype")
            query = query.where('district', '==', selectedItems.dist)
                .where('tahsil', '==', selectedItems.taluk)
                .where('userType', '==', selectedItems.userType);
        }
        else if (selectedItems.dist && selectedItems.taluk) {
            console.log("dist taluk")
            query = query.where('district', '==', selectedItems.dist)
                .where('tahsil', '==', selectedItems.taluk);
        }
        else if (selectedItems.dist && selectedItems.userType) {
            console.log("district and prof")
            query = query.where('district', '==', selectedItems.dist)
                .where('userType', '==', selectedItems.userType);
        }
        else if (selectedItems.dist) {
            console.log("district")
            query = query.where('district', '==', selectedItems.dist);
        }
        else if (selectedItems.userType) {
            console.log("userType")
            query = query.where('userType', '==', selectedItems.userType);
        }
        const querySnapshot = await query.get();
        querySnapshot.forEach((doc) => {
            userCatOnly.push(doc.id);
        });
        // console.log(userCatOnly)
        $('#exampleModal').modal('hide');
        $("#userCount").html(userCatOnly.length);
        console.log(userCatOnly.length);
    }

};

// let DataTranfer = [];
// let index = 0;

// db.collection('Sheti').where('cropMainCat', '==', 'फळभाजी').get().then((querySnapshot) => {
//     let DataTranfer2 = [];

//     const promises = [];
//     querySnapshot.forEach((doc) => {
//         const promise = db.collection('Userinfo').where('district', '==', 'पुणे').where('userID', '==', doc.data().userId).get()
//             .then((data) => {
//                 data.forEach((tran) => {
//                     DataTranfer2.push(tran.id);
//                 });
//             });
//         promises.push(promise);
//     });

//     Promise.all(promises).then(() => {
//         DataTranfer[index++] = DataTranfer2;
//         console.log(DataTranfer2);
//         console.log(DataTranfer);
//     });
// });


var dataColl = []
function pref() {
    var promises = []
    firebase.firestore().collection('Userinfo').where('userType', '==', "शेतकरी").get().then((querySnapshot) => {
        querySnapshot.forEach((doc) => {
            const promise = firebase.firestore().collection('Sheti').where('userId', '==', doc.data().userID).get().then((result) => {
                const coll = []
                result.forEach((res) => {
                    coll.push(res.id)
                })
                return coll;
            })
            promises.push(promise)
        })
        return Promise.all(promises)
    }).then((DataColl)=>{
        dataColl = DataColl.flat()
    })
}
pref()